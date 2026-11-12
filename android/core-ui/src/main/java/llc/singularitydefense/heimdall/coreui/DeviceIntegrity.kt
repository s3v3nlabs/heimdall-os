// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

/**
 * Honest reads of public or hidden-but-harmless boot properties.
 * If a value cannot be read, the label is `UNAVAILABLE` — never a
 * fabricated health score.
 */
object DeviceIntegrity {
    fun systemProperty(name: String): String? {
        return try {
            val cls = Class.forName("android.os.SystemProperties")
            val method = cls.getMethod("get", String::class.java, String::class.java)
            (method.invoke(null, name, "") as? String)?.trim()?.takeIf { it.isNotEmpty() }
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Raw AVB color / state from the running device, or UNAVAILABLE.
     * This is the property value itself (e.g. "green", "yellow"), not
     * a Heimdall health grade. Prefer attestation [VerifiedBootState]
     * when a cert is in hand — GrapheneOS is typically SelfSigned.
     */
    fun verifiedBootFromProperties(): String =
        systemProperty("ro.boot.verifiedbootstate") ?: "UNAVAILABLE"

    fun bootloaderFromProperties(): String {
        val locked = systemProperty("ro.boot.flash.locked")
        return when (locked) {
            "1" -> "LOCKED"
            "0" -> "UNLOCKED"
            null, "" -> {
                val device = systemProperty("ro.boot.vbmeta.device_state")
                when (device) {
                    "locked" -> "LOCKED"
                    "unlocked" -> "UNLOCKED"
                    null, "" -> "UNAVAILABLE"
                    else -> device
                }
            }
            else -> locked
        }
    }
}
