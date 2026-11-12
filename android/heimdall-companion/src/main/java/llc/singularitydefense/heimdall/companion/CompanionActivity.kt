// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.launch
import llc.singularitydefense.heimdall.companion.cerberus.CerberusService
import llc.singularitydefense.heimdall.companion.data.CompanionPrefs
import llc.singularitydefense.heimdall.companion.data.CompanionSettings
import llc.singularitydefense.heimdall.companion.ui.Dashboard
import llc.singularitydefense.heimdall.companion.ui.SettingsScreen
import llc.singularitydefense.heimdall.coreui.HeimdallTheme

class CompanionActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        try {
            CerberusService.start(this)
        } catch (_: Throwable) {
        }
        val prefs = CompanionPrefs(this)
        val fromAssist = intent?.getBooleanExtra(EXTRA_FROM_ASSIST, false) == true
        setContent {
            val settings by prefs.flow.collectAsState(initial = CompanionSettings())
            val scope = rememberCoroutineScope()
            var showSettings by remember { mutableStateOf(false) }
            var tokenDraft by remember { mutableStateOf("") }
            var tokenSet by remember { mutableStateOf(prefs.token() != null) }
            val inventory by CerberusService.inventory.collectAsState()
            val permissions by CerberusService.permissions.collectAsState()
            val network by CerberusService.network.collectAsState()
            val attestation by CerberusService.attestation.collectAsState()
            val lastEvent by CerberusService.lastEvent.collectAsState()

            HeimdallTheme(theme = settings.theme, accent = settings.accent) {
                BackHandler(enabled = showSettings) { showSettings = false }
                if (showSettings) {
                    SettingsScreen(
                        settings = settings,
                        tokenSet = tokenSet,
                        onTheme = { scope.launch { prefs.setTheme(it) } },
                        onAccent = { scope.launch { prefs.setAccent(it) } },
                        onHubUrl = { scope.launch { prefs.setHubUrl(it) } },
                        onHubSync = { scope.launch { prefs.setHubSync(it) } },
                        onToken = { value ->
                            prefs.setToken(value)
                            tokenSet = prefs.token() != null
                            if (value != null) tokenDraft = ""
                        },
                        tokenDraft = tokenDraft,
                        onTokenDraft = { tokenDraft = it },
                        onBack = { showSettings = false },
                    )
                } else {
                    Dashboard(
                        inventory = inventory,
                        permissions = permissions,
                        network = network,
                        attestation = attestation,
                        lastEvent = lastEvent,
                        fromAssist = fromAssist,
                        onOpenSettings = { showSettings = true },
                        onOpenAuditor = { openAuditor() },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }

    private fun openAuditor() {
        val launch = packageManager.getLaunchIntentForPackage("app.attestation.auditor")
        if (launch == null) {
            Toast.makeText(this, "GrapheneOS Auditor is not installed.", Toast.LENGTH_SHORT).show()
            return
        }
        try {
            startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Throwable) {
            Toast.makeText(this, "Could not open Auditor.", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        const val EXTRA_FROM_ASSIST = "from_assist"
    }
}
