// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.ui

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import llc.singularitydefense.heimdall.companion.agents.InventorySnapshot
import llc.singularitydefense.heimdall.companion.agents.NetworkSnapshot
import llc.singularitydefense.heimdall.companion.cerberus.CerberusEvent
import llc.singularitydefense.heimdall.coreui.CautionRibbon
import llc.singularitydefense.heimdall.coreui.CerberusReticleMark
import llc.singularitydefense.heimdall.coreui.FcnPanel
import llc.singularitydefense.heimdall.coreui.HeimdallPosture
import llc.singularitydefense.heimdall.coreui.HeimdallTerminalCard
import llc.singularitydefense.heimdall.coreui.HeimdallTypography
import llc.singularitydefense.heimdall.coreui.LocalPalette
import llc.singularitydefense.heimdall.coreui.RadialRingsBackdrop
import llc.singularitydefense.heimdall.coreui.SideNumberStrip
import llc.singularitydefense.heimdall.coreui.attestation.AttestationView
import llc.singularitydefense.heimdall.coreui.cerberusScanlines
import llc.singularitydefense.heimdall.coreui.rememberHeimdallPosture
import llc.singularitydefense.heimdall.coreui.serialOf

@Composable
fun Dashboard(
    inventory: InventorySnapshot,
    permissions: String,
    network: NetworkSnapshot,
    attestation: AttestationView,
    lastEvent: CerberusEvent?,
    fromAssist: Boolean,
    onOpenSettings: () -> Unit,
    onOpenAuditor: () -> Unit,
    postureOverride: HeimdallPosture? = null,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val posture = postureOverride ?: rememberHeimdallPosture()
    val strip = if (attestation.avbFingerprint == "UNAVAILABLE") {
        serialOf(attestation.verifiedBoot + attestation.bootloader)
    } else {
        serialOf(attestation.avbFingerprint)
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
            SideNumberStrip(strip, Modifier.fillMaxHeight())
            val body = @Composable { innerMod: Modifier ->
                DashboardBody(
                    inventory, permissions, network, attestation, lastEvent,
                    fromAssist, onOpenSettings, onOpenAuditor, posture, innerMod,
                )
            }
            when {
                posture.isTabletop -> {
                    Column(Modifier.weight(1f).padding(8.dp)) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CerberusReticleMark(Modifier.height(140.dp).fillMaxWidth(0.6f))
                                Terminal(attestation, fromAssist, lastEvent, onOpenSettings, Modifier.fillMaxWidth())
                            }
                        }
                        AgentGrid(inventory, permissions, network, attestation, onOpenAuditor, Modifier.weight(1f))
                        CautionRibbon(Modifier.padding(top = 6.dp))
                    }
                }
                posture.useTwoPane -> {
                    Column(Modifier.weight(1f).padding(8.dp)) {
                        AgentGrid(inventory, permissions, network, attestation, onOpenAuditor, Modifier.weight(1f))
                        CautionRibbon(Modifier.padding(top = 8.dp))
                    }
                    Column(
                        Modifier.weight(1f).padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            posture.postureLabel,
                            style = HeimdallTypography.labelSmall.copy(color = palette.muted, letterSpacing = 2.sp),
                        )
                        CerberusReticleMark(Modifier.weight(1f).fillMaxWidth(0.7f).padding(12.dp))
                        Terminal(attestation, fromAssist, lastEvent, onOpenSettings, Modifier.fillMaxWidth())
                    }
                }
                else -> {
                    Column(
                        Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                    ) {
                        Terminal(attestation, fromAssist, lastEvent, onOpenSettings, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                            CerberusReticleMark(Modifier.fillMaxSize().padding(8.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                        AgentGrid(inventory, permissions, network, attestation, onOpenAuditor, Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        CautionRibbon()
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardBody(
    inventory: InventorySnapshot,
    permissions: String,
    network: NetworkSnapshot,
    attestation: AttestationView,
    lastEvent: CerberusEvent?,
    fromAssist: Boolean,
    onOpenSettings: () -> Unit,
    onOpenAuditor: () -> Unit,
    posture: HeimdallPosture,
    modifier: Modifier,
) {
    // kept as a hook for screenshot tests; the callers inline the branches
}

@Composable
private fun Terminal(
    attestation: AttestationView,
    fromAssist: Boolean,
    lastEvent: CerberusEvent?,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val extra = buildString {
        append("SRC ")
        append(attestation.source)
        append("  LVL ")
        append(attestation.securityLevel)
        append("  PATCH ")
        append(attestation.patch)
        if (fromAssist) append("  VIA ASSIST")
        lastEvent?.let {
            append("\nEVT ")
            append(it::class.java.simpleName)
        }
    }
    HeimdallTerminalCard(
        verifiedBoot = attestation.verifiedBoot,
        bootloader = attestation.bootloader,
        hashBits = extra,
        onMenu = onOpenSettings,
        modifier = modifier,
    )
}

@Composable
private fun AgentGrid(
    inventory: InventorySnapshot,
    permissions: String,
    network: NetworkSnapshot,
    attestation: AttestationView,
    onOpenAuditor: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FcnPanel("FCN-01", serialOf("inventory"), Modifier.weight(1f).height(120.dp), title = "INVENTORY") {
                AgentLines(
                    InventorySnapshot.label(inventory),
                    if (inventory.sample.isEmpty()) "UNAVAILABLE" else inventory.sample.take(3).joinToString("\n"),
                )
            }
            FcnPanel("FCN-02", serialOf("permissions"), Modifier.weight(1f).height(120.dp), title = "PERMISSIONS") {
                AgentLines(
                    permissions,
                    "Unprivileged watch: package set only. Open system settings for grants.",
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FcnPanel("FCN-03", serialOf("network"), Modifier.weight(1f).height(120.dp), title = "NETWORK") {
                AgentLines(network.headline, network.addressLine)
            }
            FcnPanel("FCN-04", serialOf("attestation"), Modifier.weight(1f).height(140.dp), title = "ATTESTATION") {
                AgentLines(
                    "BOOT ${attestation.verifiedBoot}",
                    "LOADER ${attestation.bootloader}\nAVB ${attestation.avbFingerprint.take(16)}\nPATCH ${attestation.patch}",
                )
                TextButton(onClick = onOpenAuditor) {
                    Text(
                        "OPEN AUDITOR →",
                        style = HeimdallTypography.labelSmall.copy(color = palette.accent, letterSpacing = 1.sp),
                    )
                }
            }
        }
    }
}

@Composable
private fun AgentLines(headline: String, body: String) {
    val palette = LocalPalette.current
    Spacer(Modifier.height(6.dp))
    Text(headline, style = HeimdallTypography.labelLarge.copy(color = palette.panelInk, fontSize = 12.sp))
    Text(body, style = HeimdallTypography.labelSmall.copy(color = palette.muted, fontSize = 9.sp, lineHeight = 12.sp))
}
