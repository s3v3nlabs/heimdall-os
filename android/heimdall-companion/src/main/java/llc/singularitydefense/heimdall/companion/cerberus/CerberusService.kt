// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.cerberus

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.provider.Settings
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import llc.singularitydefense.heimdall.companion.CompanionActivity
import llc.singularitydefense.heimdall.companion.R
import llc.singularitydefense.heimdall.companion.agents.Agents
import llc.singularitydefense.heimdall.companion.agents.InventorySnapshot
import llc.singularitydefense.heimdall.companion.agents.NetworkSnapshot
import llc.singularitydefense.heimdall.companion.data.AuditDatabase
import llc.singularitydefense.heimdall.companion.data.AuditEntry
import llc.singularitydefense.heimdall.coreui.attestation.AttestationView

class CerberusService : LifecycleService() {

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    override fun onCreate() {
        super.onCreate()
        instance = this
        ensureChannel()
        startForeground(NOTIF_ID, notification())
        val dao = AuditDatabase.create(this).auditDao()
        val supervisor = CerberusSupervisor(lifecycleScope)
        CerberusService.supervisor = supervisor
        supervisor.start(
            listOf(
                Agents.inventory(this, dao) { _inventory.value = it },
                Agents.permissions(this, dao) { _permissions.value = it },
                Agents.network(this, dao) { _network.value = it },
                Agents.attestation(this, dao) { _attestation.value = it },
            ),
        )
        lifecycleScope.launch {
            supervisor.events.collect { ev ->
                _lastEvent.value = ev
                when (ev) {
                    is CerberusEvent.OpenSettings -> openSettings(ev.action)
                    is CerberusEvent.Alert -> Unit
                    is CerberusEvent.Recommendation -> Unit
                    is CerberusEvent.AgentRestarted -> dao.insert(
                        AuditEntry(atMs = ev.atMs, kind = "restart", message = "${ev.agent}: ${ev.reason}"),
                    )
                    is CerberusEvent.AgentFailed -> dao.insert(
                        AuditEntry(atMs = ev.atMs, kind = "fail", message = "${ev.agent}: ${ev.reason}"),
                    )
                    else -> Unit
                }
            }
        }
    }

    override fun onDestroy() {
        supervisor?.shutdown()
        if (instance === this) instance = null
        super.onDestroy()
    }

    private fun openSettings(action: String?) {
        val intent = Intent(action ?: Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (_: Throwable) {
            }
        }
    }

    private fun ensureChannel() {
        val mgr = getSystemService(NotificationManager::class.java)
        mgr.createNotificationChannel(
            NotificationChannel(CHANNEL, "Cerberus supervisor", NotificationManager.IMPORTANCE_LOW)
                .apply { description = "Local integrity supervisor. No network unless you opted in." },
        )
    }

    private fun notification(): Notification {
        val pi = PendingIntent.getActivity(
            this, 0,
            Intent(this, CompanionActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setContentTitle("Heimdall companion")
            .setContentText(getString(R.string.fgs_notification))
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentIntent(pi)
            .setOngoing(true)
            .setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    companion object {
        const val CHANNEL = "cerberus"
        const val NOTIF_ID = 7

        @Volatile
        var instance: CerberusService? = null
            private set

        @Volatile
        var supervisor: CerberusSupervisor? = null
            private set

        private val _inventory = MutableStateFlow(InventorySnapshot.UNAVAILABLE)
        val inventory: StateFlow<InventorySnapshot> = _inventory.asStateFlow()

        private val _permissions = MutableStateFlow("UNAVAILABLE")
        val permissions: StateFlow<String> = _permissions.asStateFlow()

        private val _network = MutableStateFlow(NetworkSnapshot(emptyList(), emptyList(), null))
        val network: StateFlow<NetworkSnapshot> = _network.asStateFlow()

        private val _attestation = MutableStateFlow(AttestationView.UNAVAILABLE)
        val attestation: StateFlow<AttestationView> = _attestation.asStateFlow()

        private val _lastEvent = MutableStateFlow<CerberusEvent?>(null)
        val lastEvent: StateFlow<CerberusEvent?> = _lastEvent.asStateFlow()

        fun start(context: Context) {
            val i = Intent(context, CerberusService::class.java)
            context.startForegroundService(i)
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            CerberusService.start(context)
        }
    }
}
