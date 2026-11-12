// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher

import android.os.Build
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import llc.singularitydefense.heimdall.coreui.HeimdallTheme
import llc.singularitydefense.heimdall.coreui.attestation.AttestationProbe
import llc.singularitydefense.heimdall.coreui.attestation.AttestationView
import llc.singularitydefense.heimdall.coreui.serialOf
import llc.singularitydefense.heimdall.launcher.ui.AppDrawer
import llc.singularitydefense.heimdall.launcher.ui.HomeScreen
import llc.singularitydefense.heimdall.launcher.ui.LauncherPane
import llc.singularitydefense.heimdall.launcher.ui.SettingsScreen

class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = OperatorPrefs(this)
        setContent {
            val settings by prefs.flow.collectAsState(initial = OperatorSettings())
            val scope = rememberCoroutineScope()
            var pane by remember { mutableStateOf(LauncherPane.HOME) }
            var apps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
            var attestation by remember { mutableStateOf(AttestationView.UNAVAILABLE) }
            var query by remember { mutableStateOf("") }

            LaunchedEffect(Unit) {
                apps = withContext(Dispatchers.Default) { AppCatalog.list(this@LauncherActivity) }
                attestation = withContext(Dispatchers.Default) {
                    AttestationProbe.probe(this@LauncherActivity)
                }
            }

            val fingerprint = Build.FINGERPRINT.ifBlank { "UNAVAILABLE" }
            val barcode = if (fingerprint == "UNAVAILABLE") {
                "UNAVAILABLE"
            } else {
                fingerprint
            }
            val strip = if (fingerprint == "UNAVAILABLE") "----" else serialOf(fingerprint)

            HeimdallTheme(theme = settings.theme, accent = settings.accent) {
                BackHandler(enabled = pane != LauncherPane.HOME) {
                    pane = LauncherPane.HOME
                }
                when (pane) {
                    LauncherPane.HOME -> HomeScreen(
                        settings = settings,
                        attestation = attestation,
                        apps = apps,
                        scan = AppCatalog.scanProgress(apps),
                        barcodePayload = barcode,
                        stripDigits = strip,
                        onLaunch = { app ->
                            try {
                                startActivity(app.launchIntent)
                            } catch (_: Throwable) {
                                Toast.makeText(this, "Could not launch ${app.label}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onOpenDrawer = { pane = LauncherPane.DRAWER },
                        onOpenSettings = { pane = LauncherPane.SETTINGS },
                        onAbort = { pane = LauncherPane.HOME },
                        modifier = Modifier.fillMaxSize(),
                    )
                    LauncherPane.DRAWER -> AppDrawer(
                        apps = apps,
                        query = query,
                        onQuery = { query = it },
                        onLaunch = { app ->
                            try {
                                startActivity(app.launchIntent)
                            } catch (_: Throwable) {
                                Toast.makeText(this, "Could not launch ${app.label}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onBack = { pane = LauncherPane.HOME },
                    )
                    LauncherPane.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onTheme = { scope.launch { prefs.setTheme(it) } },
                        onAccent = { scope.launch { prefs.setAccent(it) } },
                        onHubUrl = { scope.launch { prefs.setHubUrl(it) } },
                        onBack = { pane = LauncherPane.HOME },
                    )
                }
            }
        }
    }
}
