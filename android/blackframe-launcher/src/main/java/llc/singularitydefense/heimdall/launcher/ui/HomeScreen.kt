// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import llc.singularitydefense.heimdall.coreui.AbortTile
import llc.singularitydefense.heimdall.coreui.CautionRibbon
import llc.singularitydefense.heimdall.coreui.CerberusReticleMark
import llc.singularitydefense.heimdall.coreui.FcnAppTile
import llc.singularitydefense.heimdall.coreui.HeimdallPosture
import llc.singularitydefense.heimdall.coreui.HeimdallTerminalCard
import llc.singularitydefense.heimdall.coreui.HeimdallTypography
import llc.singularitydefense.heimdall.coreui.IntegrityScanCard
import llc.singularitydefense.heimdall.coreui.LocalPalette
import llc.singularitydefense.heimdall.coreui.RadialRingsBackdrop
import llc.singularitydefense.heimdall.coreui.ScanProgress
import llc.singularitydefense.heimdall.coreui.SideNumberStrip
import llc.singularitydefense.heimdall.coreui.cerberusScanlines
import llc.singularitydefense.heimdall.coreui.fcnCode
import llc.singularitydefense.heimdall.coreui.rememberHeimdallPosture
import llc.singularitydefense.heimdall.coreui.serialOf
import llc.singularitydefense.heimdall.coreui.attestation.AttestationView
import llc.singularitydefense.heimdall.launcher.HubIntents
import llc.singularitydefense.heimdall.launcher.LaunchableApp
import llc.singularitydefense.heimdall.launcher.OperatorSettings

enum class LauncherPane { HOME, DRAWER, SETTINGS }

@Composable
fun HomeScreen(
    settings: OperatorSettings,
    attestation: AttestationView,
    apps: List<LaunchableApp>,
    scan: ScanProgress,
    barcodePayload: String,
    stripDigits: String,
    onLaunch: (LaunchableApp) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onAbort: () -> Unit,
    postureOverride: HeimdallPosture? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val posture = postureOverride ?: rememberHeimdallPosture()
    val pins = apps.filter { it.packageName != context.packageName }.take(8)
    val buttons = listOf(
        "VAULT" to { HubIntents.openHub(context, settings.hubUrl, HubIntents.PATH_VAULT) },
        "AUDIT" to { HubIntents.openHub(context, settings.hubUrl, HubIntents.PATH_AUDIT) },
        "COMPUTE" to { HubIntents.openHub(context, settings.hubUrl, HubIntents.PATH_COMPUTE) },
        "MAP" to { HubIntents.openHub(context, settings.hubUrl, HubIntents.PATH_MAP) },
        "CERBERUS" to { HubIntents.openCompanion(context) },
        "COMMS" to { HubIntents.openHub(context, settings.hubUrl, HubIntents.PATH_COMMS) },
    )
    val buttonCodes = listOf("FCN-01", "FCN-02", "FCN-03", "FCN-04", "FCN-05", "FCN-06")
    val hashBits = buildString {
        append("SRC ")
        append(attestation.source)
        append("  PATCH ")
        append(attestation.patch)
        if (attestation.avbFingerprint != "UNAVAILABLE") {
            append("  AVB ")
            append(attestation.avbFingerprint.take(16))
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(palette.background)
            .cerberusScanlines()
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        RadialRingsBackdrop()
        Row(Modifier.fillMaxSize()) {
            SideNumberStrip(stripDigits, Modifier.fillMaxHeight())
            when {
                posture.isTabletop -> {
                    Column(Modifier.weight(1f).fillMaxHeight().padding(end = 10.dp, start = 4.dp)) {
                        TopDeck(
                            attestation, hashBits, onOpenSettings, scan,
                            serialOf(barcodePayload), buttons, buttonCodes, barcodePayload,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                        Spacer(Modifier.height(8.dp))
                        AppGrid(pins, onLaunch, onAbort, onOpenDrawer, Modifier.weight(1f).fillMaxWidth())
                        CautionRibbon(Modifier.padding(vertical = 6.dp))
                    }
                }
                posture.useTwoPane -> {
                    Column(
                        Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp, vertical = 8.dp),
                    ) {
                        TopDeck(
                            attestation, hashBits, onOpenSettings, scan,
                            serialOf(barcodePayload), buttons, buttonCodes, barcodePayload,
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                        )
                        CautionRibbon(Modifier.padding(vertical = 8.dp))
                    }
                    Column(
                        Modifier.weight(1f).fillMaxHeight().padding(end = 10.dp, top = 8.dp, bottom = 8.dp),
                    ) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            CerberusReticleMark(Modifier.height(96.dp).fillMaxWidth(0.5f))
                        }
                        Text(
                            posture.postureLabel,
                            style = HeimdallTypography.labelSmall.copy(color = palette.muted, letterSpacing = 2.sp),
                            modifier = Modifier.padding(bottom = 6.dp),
                        )
                        AppGrid(pins, onLaunch, onAbort, onOpenDrawer, Modifier.weight(1f).fillMaxWidth())
                    }
                }
                else -> {
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                    ) {
                        TopDeck(
                            attestation, hashBits, onOpenSettings, scan,
                            serialOf(barcodePayload), buttons, buttonCodes, barcodePayload,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(Modifier.height(10.dp))
                        AppGrid(pins, onLaunch, onAbort, onOpenDrawer, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        CautionRibbon()
                    }
                }
            }
        }
    }
}

@Composable
private fun TopDeck(
    attestation: AttestationView,
    hashBits: String,
    onOpenSettings: () -> Unit,
    scan: ScanProgress,
    scanSerial: String,
    buttons: List<Pair<String, () -> Unit>>,
    buttonCodes: List<String>,
    barcodePayload: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        HeimdallTerminalCard(
            verifiedBoot = attestation.verifiedBoot,
            bootloader = attestation.bootloader,
            hashBits = hashBits,
            onMenu = onOpenSettings,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(10.dp))
        IntegrityScanCard(
            scan = scan,
            serial = scanSerial,
            buttons = buttons,
            barcodePayload = barcodePayload,
            buttonCodes = buttonCodes,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AppGrid(
    pins: List<LaunchableApp>,
    onLaunch: (LaunchableApp) -> Unit,
    onAbort: () -> Unit,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Column(modifier) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 8.dp
            val count = pins.size + 1 // last cell is the X; no fabricated apps
            Column(verticalArrangement = Arrangement.spacedBy(gap)) {
                (0 until count).toList().chunked(3).forEach { row ->
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(gap),
                    ) {
                        row.forEach { i ->
                            Box(Modifier.weight(1f)) {
                                if (i < pins.size) {
                                    val app = pins[i]
                                    val painter = rememberDrawablePainter(app.icon)
                                    FcnAppTile(
                                        fcn = fcnCode(i + 11),
                                        serial = app.serial,
                                        label = app.label,
                                        painter = painter,
                                        onClick = { onLaunch(app) },
                                        modifier = Modifier.aspectRatio(1f),
                                    )
                                } else {
                                    AbortTile(onClick = onAbort, modifier = Modifier.aspectRatio(1f))
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        TextButton(onClick = onOpenDrawer, modifier = Modifier.align(Alignment.End)) {
            Text(
                "APPS →",
                style = HeimdallTypography.labelLarge.copy(color = palette.accent, letterSpacing = 2.sp),
            )
        }
    }
}
