// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import llc.singularitydefense.heimdall.coreui.ScanProgress
import llc.singularitydefense.heimdall.coreui.serialOf
import java.security.MessageDigest

data class LaunchableApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable?,
) {
    val serial: String get() = serialOf(packageName)
    val launchIntent: Intent
        get() = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setClassName(packageName, activityName)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}

object AppCatalog {
    fun list(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val flags = PackageManager.ResolveInfoFlags.of(0L)
        return try {
            pm.queryIntentActivities(intent, flags)
                .mapNotNull { ri ->
                    val ai = ri.activityInfo ?: return@mapNotNull null
                    val label = ri.loadLabel(pm)?.toString()?.ifBlank { ai.packageName }
                        ?: ai.packageName
                    LaunchableApp(
                        label = label,
                        packageName = ai.packageName,
                        activityName = ai.name,
                        icon = try { ri.loadIcon(pm) } catch (_: Throwable) { null },
                    )
                }
                .distinctBy { it.packageName + "/" + it.activityName }
                .sortedBy { it.label.lowercase() }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    /** Real inventory progress. Waveform is derived from package-name hashes, never invented. */
    fun scanProgress(apps: List<LaunchableApp>): ScanProgress {
        if (apps.isEmpty()) {
            return ScanProgress(running = false, done = 0, total = 0, waveform = emptyList())
        }
        val waveform = apps.take(48).map { app ->
            val d = MessageDigest.getInstance("SHA-256").digest(app.packageName.toByteArray())
            ((d[0].toInt() and 0xFF) / 255f)
        }
        return ScanProgress(
            running = false,
            done = apps.size,
            total = apps.size,
            waveform = waveform,
        )
    }
}
