// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.cerberus

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

class CerberusSupervisorTest {

    @Test
    fun notifyTaskEmitsAlert() = runTest {
        val events = mutableListOf<CerberusEvent>()
        val sup = CerberusSupervisor(this, heartbeatTimeoutMs = 10_000)
        val collected = launch { sup.events.collect { events.add(it) } }
        sup.start(emptyList())
        sup.submit(CerberusTask.Notify("perm", "Camera granted to an app"))
        testScheduler.runCurrent()
        assertThat(events.filterIsInstance<CerberusEvent.Alert>()).hasSize(1)
        assertThat(events.filterIsInstance<CerberusEvent.Alert>().first().title).isEqualTo("perm")
        collected.cancel()
        sup.shutdown()
    }

    @Test
    fun recommendAndOpenSettingsOnly() = runTest {
        val events = mutableListOf<CerberusEvent>()
        val sup = CerberusSupervisor(this, heartbeatTimeoutMs = 10_000)
        val collected = launch { sup.events.collect { events.add(it) } }
        sup.start(emptyList())
        sup.submit(CerberusTask.Recommend("Open Auditor to attest this device."))
        sup.submit(CerberusTask.OpenSettings("android.settings.SECURITY_SETTINGS"))
        testScheduler.runCurrent()
        assertThat(events.filterIsInstance<CerberusEvent.Recommendation>()).hasSize(1)
        assertThat(events.filterIsInstance<CerberusEvent.OpenSettings>()).hasSize(1)
        collected.cancel()
        sup.shutdown()
    }

    @Test
    fun heartbeatTimeoutRestartsAgent() = runTest {
        val clock = AtomicLong(1_000L)
        val starts = AtomicInteger(0)
        val firstBeat = CompletableDeferred<Unit>()
        val sleeperGate = CompletableDeferred<Unit>()
        val sup = CerberusSupervisor(
            parentScope = this,
            heartbeatTimeoutMs = 1_000L,
            clock = { clock.get() },
            sleeper = {
                if (!sleeperGate.isCompleted) sleeperGate.complete(Unit)
                kotlinx.coroutines.delay(it)
            },
        )
        val events = mutableListOf<CerberusEvent>()
        val collected = launch { sup.events.collect { events.add(it) } }
        sup.start(
            listOf(
                NamedAgent("probe") { rt ->
                    starts.incrementAndGet()
                    rt.heartbeat()
                    if (!firstBeat.isCompleted) firstBeat.complete(Unit)
                    awaitCancellation()
                },
            ),
        )
        firstBeat.await()
        assertThat(starts.get()).isEqualTo(1)
        clock.addAndGet(2_500L)
        sup.checkTimeouts()
        testScheduler.runCurrent()
        assertThat(starts.get()).isEqualTo(2)
        assertThat(sup.restartCount("probe")).isEqualTo(1)
        assertThat(events.filterIsInstance<CerberusEvent.AgentRestarted>()).isNotEmpty()
        collected.cancel()
        sup.shutdown()
    }

    @Test
    fun failedAgentDoesNotCancelSibling() = runTest {
        val clock = AtomicLong(0)
        val siblingBeats = AtomicInteger(0)
        val failed = CompletableDeferred<Unit>()
        val sup = CerberusSupervisor(
            parentScope = this,
            heartbeatTimeoutMs = 5_000L,
            clock = { clock.get() },
        )
        val events = mutableListOf<CerberusEvent>()
        val collected = launch { sup.events.collect { events.add(it) } }
        sup.start(
            listOf(
                NamedAgent("boom") { _ ->
                    failed.complete(Unit)
                    error("intentional")
                },
                NamedAgent("ok") { rt ->
                    while (true) {
                        rt.heartbeat()
                        siblingBeats.incrementAndGet()
                        kotlinx.coroutines.delay(10)
                    }
                },
            ),
        )
        failed.await()
        advanceTimeBy(50)
        testScheduler.runCurrent()
        assertThat(events.filterIsInstance<CerberusEvent.AgentFailed>().map { it.agent })
            .contains("boom")
        assertThat(siblingBeats.get()).isAtLeast(1)
        assertThat(sup.isRunning).isTrue()
        collected.cancel()
        sup.shutdown()
    }
}
