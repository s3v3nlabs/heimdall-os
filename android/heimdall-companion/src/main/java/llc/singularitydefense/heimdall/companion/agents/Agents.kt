// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.agents

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import llc.singularitydefense.heimdall.companion.cerberus.CerberusEvent
import llc.singularitydefense.heimdall.companion.cerberus.NamedAgent
import llc.singularitydefense.heimdall.companion.data.AuditDao
import llc.singularitydefense.heimdall.companion.data.AuditEntry
import kotlin.coroutines.coroutineContext

object Agents {
    fun inventory(context: Context, dao: AuditDao, onUpdate: (InventorySnapshot) -> Unit) =
        NamedAgent("inventory") { rt ->
            var last: Set<String> = emptySet()
            var first = true
            while (coroutineContext.isActive) {
                val snap = DeviceAgents.inventory(context)
                onUpdate(snap)
                rt.heartbeat()
                if (snap.packages >= 0) {
                    val now = snap.sample.toSet()
                    if (!first) {
                        val added = now - last
                        val removed = last - now
                        added.forEach { pkg ->
                            dao.insert(AuditEntry(atMs = System.currentTimeMillis(), kind = "package", message = "added $pkg"))
                            rt.emit(CerberusEvent.Alert("package", "added $pkg", System.currentTimeMillis()))
                        }
                        removed.forEach { pkg ->
                            dao.insert(AuditEntry(atMs = System.currentTimeMillis(), kind = "package", message = "removed $pkg"))
                        }
                    } else {
                        first = false
                        dao.insert(
                            AuditEntry(
                                atMs = System.currentTimeMillis(),
                                kind = "inventory",
                                message = "${snap.packages} launchable packages",
                            ),
                        )
                    }
                    last = now
                }
                delay(15_000)
            }
        }

    fun permissions(context: Context, dao: AuditDao, onUpdate: (String) -> Unit) =
        NamedAgent("permissions") { rt ->
            // Unprivileged: we can only observe package add/remove/replace, not every
            // AppOps grant. The headline is honest about that limit.
            var lastSig = signature(context)
            onUpdate(if (lastSig < 0) "UNAVAILABLE" else "WATCHING")
            while (coroutineContext.isActive) {
                rt.heartbeat()
                val sig = signature(context)
                if (sig >= 0 && lastSig >= 0 && sig != lastSig) {
                    val msg = "package set changed (signature $lastSig → $sig)"
                    dao.insert(AuditEntry(atMs = System.currentTimeMillis(), kind = "permission", message = msg))
                    rt.emit(CerberusEvent.Recommendation("Review app permissions in system settings.", System.currentTimeMillis()))
                    onUpdate("CHANGED")
                } else if (sig < 0) {
                    onUpdate("UNAVAILABLE")
                } else {
                    onUpdate("WATCHING")
                }
                lastSig = sig
                delay(15_000)
            }
        }

    fun network(context: Context, dao: AuditDao, onUpdate: (NetworkSnapshot) -> Unit) =
        NamedAgent("network") { rt ->
            var last: String? = null
            while (coroutineContext.isActive) {
                val snap = DeviceAgents.network(context)
                onUpdate(snap)
                rt.heartbeat()
                val key = snap.headline
                if (last != null && last != key) {
                    dao.insert(
                        AuditEntry(
                            atMs = System.currentTimeMillis(),
                            kind = "network",
                            message = "transport $last → $key",
                        ),
                    )
                }
                last = key
                delay(8_000)
            }
        }

    fun attestation(context: Context, dao: AuditDao, onUpdate: (llc.singularitydefense.heimdall.coreui.attestation.AttestationView) -> Unit) =
        NamedAgent("attestation") { rt ->
            var first = true
            while (coroutineContext.isActive) {
                val view = DeviceAgents.attestation(context)
                onUpdate(view)
                rt.heartbeat()
                if (first) {
                    first = false
                    dao.insert(
                        AuditEntry(
                            atMs = System.currentTimeMillis(),
                            kind = "attestation",
                            message = "boot=${view.verifiedBoot} loader=${view.bootloader} src=${view.source}",
                        ),
                    )
                }
                delay(30_000)
            }
        }

    private fun signature(context: Context): Int {
        return try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
                .sumOf { it.activityInfo.packageName.hashCode() }
        } catch (_: Throwable) {
            -1
        }
    }
}
