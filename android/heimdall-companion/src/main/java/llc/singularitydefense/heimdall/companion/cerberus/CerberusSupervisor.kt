// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.cerberus

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import java.util.concurrent.ConcurrentHashMap

/**
 * Defensive supervisor: SupervisorJob, SharedFlow bus, Channel tasking.
 * Tasks are limited to unprivileged actions (alert, open settings, recommend).
 * A silent agent is cancelled and restarted after [heartbeatTimeoutMs].
 */
sealed class CerberusEvent {
    data class Heartbeat(val agent: String, val atMs: Long) : CerberusEvent()
    data class AgentRestarted(val agent: String, val reason: String, val atMs: Long) : CerberusEvent()
    data class AgentFailed(val agent: String, val reason: String, val atMs: Long) : CerberusEvent()
    data class Alert(val title: String, val body: String, val atMs: Long) : CerberusEvent()
    data class Recommendation(val text: String, val atMs: Long) : CerberusEvent()
    data class OpenSettings(val action: String?, val atMs: Long) : CerberusEvent()
}

sealed class CerberusTask {
    data class Notify(val title: String, val body: String) : CerberusTask()
    data class OpenSettings(val action: String? = null) : CerberusTask()
    data class Recommend(val text: String) : CerberusTask()
}

class AgentRuntime internal constructor(
    val name: String,
    private val supervisor: CerberusSupervisor,
) {
    fun heartbeat() = supervisor.heartbeat(name)
    suspend fun emit(event: CerberusEvent) = supervisor.emit(event)
    fun submit(task: CerberusTask) = supervisor.submit(task)
}

fun interface AgentSpec {
    suspend fun run(runtime: AgentRuntime)
    // name is provided separately
}

data class NamedAgent(
    val name: String,
    val run: suspend (AgentRuntime) -> Unit,
)

class CerberusSupervisor(
    parentScope: CoroutineScope,
    val heartbeatTimeoutMs: Long = 15_000L,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val sleeper: suspend (Long) -> Unit = { delay(it) },
) {
    private val job = SupervisorJob(parentScope.coroutineContext[Job])
    private val scope = parentScope + job

    private val _events = MutableSharedFlow<CerberusEvent>(
        replay = 0,
        extraBufferCapacity = 128,
    )
    val events: SharedFlow<CerberusEvent> = _events.asSharedFlow()

    private val tasks = Channel<CerberusTask>(Channel.UNLIMITED)
    private val lastBeat = ConcurrentHashMap<String, Long>()
    private val agentJobs = ConcurrentHashMap<String, Job>()
    private val specs = ConcurrentHashMap<String, NamedAgent>()
    private val restarts = ConcurrentHashMap<String, Int>()
    private var watchdog: Job? = null
    private var dispatcher: Job? = null

    val isRunning: Boolean get() = job.isActive

    fun restartCount(agent: String): Int = restarts[agent] ?: 0

    fun lastHeartbeat(agent: String): Long? = lastBeat[agent]

    fun start(agents: List<NamedAgent>) {
        dispatcher?.cancel()
        dispatcher = scope.launch {
            for (task in tasks) handle(task)
        }
        agents.forEach { spawn(it, reason = null) }
        watchdog?.cancel()
        watchdog = scope.launch {
            while (isActive) {
                sleeper((heartbeatTimeoutMs / 2).coerceAtLeast(1L))
                checkTimeouts()
            }
        }
    }

    fun submit(task: CerberusTask) {
        tasks.trySend(task)
    }

    fun heartbeat(agent: String) {
        val now = clock()
        lastBeat[agent] = now
        _events.tryEmit(CerberusEvent.Heartbeat(agent, now))
    }

    suspend fun emit(event: CerberusEvent) {
        _events.emit(event)
    }

    fun checkTimeouts() {
        val now = clock()
        for (agent in specs.values.toList()) {
            val last = lastBeat[agent.name] ?: 0L
            if (now - last > heartbeatTimeoutMs) {
                val running = agentJobs[agent.name]
                if (running?.isActive == true) {
                    running.cancel()
                }
                spawn(agent, reason = "heartbeat timeout")
            }
        }
    }

    fun shutdown() {
        watchdog?.cancel()
        dispatcher?.cancel()
        agentJobs.values.forEach { it.cancel() }
        job.cancel()
    }

    private fun spawn(agent: NamedAgent, reason: String?) {
        specs[agent.name] = agent
        agentJobs[agent.name]?.cancel()
        lastBeat[agent.name] = clock()
        if (reason != null) {
            restarts[agent.name] = (restarts[agent.name] ?: 0) + 1
            _events.tryEmit(CerberusEvent.AgentRestarted(agent.name, reason, clock()))
        }
        agentJobs[agent.name] = scope.launch {
            try {
                agent.run(AgentRuntime(agent.name, this@CerberusSupervisor))
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                _events.tryEmit(
                    CerberusEvent.AgentFailed(agent.name, t.message ?: t::class.java.simpleName, clock()),
                )
                // Watchdog will restart once the last beat ages out.
            }
        }
    }

    private suspend fun handle(task: CerberusTask) {
        val now = clock()
        when (task) {
            is CerberusTask.Notify ->
                _events.emit(CerberusEvent.Alert(task.title, task.body, now))
            is CerberusTask.OpenSettings ->
                _events.emit(CerberusEvent.OpenSettings(task.action, now))
            is CerberusTask.Recommend ->
                _events.emit(CerberusEvent.Recommendation(task.text, now))
        }
    }
}
