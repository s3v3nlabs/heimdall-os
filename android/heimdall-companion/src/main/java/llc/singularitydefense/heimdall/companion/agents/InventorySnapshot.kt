// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.agents

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.LinkProperties
import llc.singularitydefense.heimdall.coreui.attestation.AttestationProbe
import llc.singularitydefense.heimdall.coreui.attestation.AttestationView

data class InventorySnapshot(
    val packages: Int,
    val sample: List<String>,
) {
    companion object {
        val UNAVAILABLE = InventorySnapshot(packages = -1, sample = emptyList())
        val label: (InventorySnapshot) -> String = { s ->
            if (s.packages < 0) "UNAVAILABLE" else "${s.packages} PACKAGES"
        }
    }
}

data class NetworkSnapshot(
    val transports: List<String>,
    val addresses: List<String>,
    val validated: Boolean?,
) {
    val headline: String
        get() = when {
            transports.isEmpty() && addresses.isEmpty() -> "UNAVAILABLE"
            transports.isEmpty() -> "NO TRANSPORT"
            else -> transports.joinToString(" · ")
        }
    val addressLine: String
        get() = addresses.joinToString(", ").ifBlank { "UNAVAILABLE" }
}

object DeviceAgents {
    fun inventory(context: Context): InventorySnapshot {
        return try {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val list = pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
            InventorySnapshot(
                packages = list.size,
                sample = list.map { it.activityInfo.packageName }.distinct().sorted().take(12),
            )
        } catch (_: Throwable) {
            InventorySnapshot.UNAVAILABLE
        }
    }

    fun network(context: Context): NetworkSnapshot {
        return try {
            val cm = context.getSystemService(ConnectivityManager::class.java)
                ?: return NetworkSnapshot(emptyList(), emptyList(), null)
            val net = cm.activeNetwork
            val caps = net?.let { cm.getNetworkCapabilities(it) }
            val links: LinkProperties? = net?.let { cm.getLinkProperties(it) }
            val transports = buildList {
                if (caps == null) return@buildList
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) add("WIFI")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) add("CELL")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) add("VPN")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) add("ETH")
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH)) add("BT")
            }
            val addresses = links?.linkAddresses
                ?.map { it.address.hostAddress ?: it.toString() }
                ?.filter { it.isNotBlank() }
                .orEmpty()
            val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            NetworkSnapshot(transports, addresses, validated)
        } catch (_: Throwable) {
            NetworkSnapshot(emptyList(), emptyList(), null)
        }
    }

    fun attestation(context: Context): AttestationView = AttestationProbe.probe(context)
}
