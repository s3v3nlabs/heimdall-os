// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object HubIntents {
    const val PATH_VAULT = "/vault"
    const val PATH_AUDIT = "/heimdall"
    const val PATH_COMPUTE = "/compute"
    const val PATH_MAP = "/intelligence/kepler"
    const val PATH_COMMS = "/companion"

    const val COMPANION_PKG = "llc.singularitydefense.heimdall.companion"
    const val COMPANION_ACTIVITY = "llc.singularitydefense.heimdall.companion.CompanionActivity"
    const val AUDITOR_PKG = "app.attestation.auditor"

    fun openHub(context: Context, hubUrl: String, path: String) {
        val base = hubUrl.trim().trimEnd('/')
        if (base.isEmpty()) {
            Toast.makeText(
                context,
                "Set a Command Hub URL in settings. Nothing was opened.",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        if (!base.startsWith("https://")) {
            Toast.makeText(
                context,
                "Hub URL must be https:// — refused.",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val uri = Uri.parse(base + path)
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
            Toast.makeText(context, "No browser available.", Toast.LENGTH_SHORT).show()
        }
    }

    fun openCompanion(context: Context) {
        val intent = Intent().setClassName(COMPANION_PKG, COMPANION_ACTIVITY)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
            Toast.makeText(
                context,
                "Heimdall companion is not installed.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    fun openAuditor(context: Context) {
        val launch = context.packageManager.getLaunchIntentForPackage(AUDITOR_PKG)
        if (launch == null) {
            Toast.makeText(
                context,
                "GrapheneOS Auditor is not installed.",
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        try {
            context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
            Toast.makeText(context, "Could not open Auditor.", Toast.LENGTH_SHORT).show()
        }
    }
}
