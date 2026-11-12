// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** Original KUZE-style unit code (not the third-party "FCN-0N" prefix). */
fun hxCode(index: Int): String = "HX-%02d".format(index)

/** Panel unit code used by Cerberus Control (FCN-01 …). */
fun fcnCode(index: Int): String = "FCN-%02d".format(index)

/** Stable short serial derived from a real identifier (package name, build fingerprint, …). */
fun serialOf(seed: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(seed.toByteArray(Charsets.UTF_8))
    return digest.take(4).joinToString("") { "%02x".format(it) }
}

fun formatUtc(epochMs: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(Date(epochMs))
}

fun formatUtcShort(epochMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(Date(epochMs))
}

fun formatLocalClock(epochMs: Long): String {
    val fmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return fmt.format(Date(epochMs))
}

fun formatLocalDate(epochMs: Long): String {
    val fmt = SimpleDateFormat("EEE dd MMM yyyy", Locale.US)
    return fmt.format(Date(epochMs)).uppercase(Locale.US)
}

fun formatLocalDateShort(epochMs: Long): String {
    val fmt = SimpleDateFormat("EEE dd MMM", Locale.US)
    return fmt.format(Date(epochMs)).uppercase(Locale.US)
}

fun formatPatchLevel(value: Int): String {
    val s = value.toString()
    return when (s.length) {
        6 -> "${s.substring(0, 4)}-${s.substring(4, 6)}"
        8 -> "${s.substring(0, 4)}-${s.substring(4, 6)}-${s.substring(6, 8)}"
        else -> s
    }
}

fun hexFingerprint(bytes: ByteArray?): String {
    if (bytes == null || bytes.isEmpty()) return "—"
    return bytes.joinToString("") { "%02x".format(it) }
}
