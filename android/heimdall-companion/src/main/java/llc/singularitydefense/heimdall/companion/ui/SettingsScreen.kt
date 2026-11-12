// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.companion.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import llc.singularitydefense.heimdall.companion.BuildConfig
import llc.singularitydefense.heimdall.companion.data.CompanionSettings
import llc.singularitydefense.heimdall.coreui.CautionRibbon
import llc.singularitydefense.heimdall.coreui.CerberusAccentOption
import llc.singularitydefense.heimdall.coreui.FcnPanel
import llc.singularitydefense.heimdall.coreui.HeimdallTypography
import llc.singularitydefense.heimdall.coreui.HeimdallVisualTheme
import llc.singularitydefense.heimdall.coreui.LocalPalette
import llc.singularitydefense.heimdall.coreui.ThemeAccentPicker
import llc.singularitydefense.heimdall.coreui.serialOf

@Composable
fun SettingsScreen(
    settings: CompanionSettings,
    tokenSet: Boolean,
    onTheme: (HeimdallVisualTheme) -> Unit,
    onAccent: (CerberusAccentOption) -> Unit,
    onHubUrl: (String) -> Unit,
    onHubSync: (Boolean) -> Unit,
    onToken: (String?) -> Unit,
    tokenDraft: String,
    onTokenDraft: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Column(
        modifier
            .fillMaxSize()
            .background(palette.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        TextButton(onClick = onBack) {
            Text("← DASHBOARD", style = HeimdallTypography.labelLarge.copy(color = palette.accent))
        }
        FcnPanel("FCN-00", serialOf("companion-settings"), Modifier.fillMaxWidth(), title = "OPERATOR SETTINGS") {
            Spacer(Modifier.height(12.dp))
            ThemeAccentPicker(settings.theme, settings.accent, onTheme, onAccent)
            Spacer(Modifier.height(18.dp))
            Text(
                "COMMAND HUB (OPT-IN)",
                style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
            )
            Spacer(Modifier.height(8.dp))
            BasicTextField(
                value = settings.hubUrl,
                onValueChange = onHubUrl,
                singleLine = true,
                textStyle = HeimdallTypography.bodyMedium.copy(color = palette.panelInk),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background, RoundedCornerShape(4.dp))
                    .border(1.dp, palette.surfaceEdge.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(12.dp),
                decorationBox = { inner ->
                    if (settings.hubUrl.isEmpty()) {
                        Text("https://  (empty: no hub)", style = HeimdallTypography.bodyMedium.copy(color = palette.dim))
                    }
                    inner()
                },
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("HUB SYNC", style = HeimdallTypography.labelLarge.copy(color = palette.panelInk))
                    Text(
                        "Default OFF. HTTPS only. Nothing leaves the device until you turn this on and set a token.",
                        style = HeimdallTypography.labelSmall.copy(color = palette.dim),
                    )
                }
                Switch(
                    checked = settings.hubSyncEnabled,
                    onCheckedChange = onHubSync,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = palette.accent,
                        checkedTrackColor = palette.accent.copy(alpha = 0.4f),
                    ),
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (tokenSet) "BEARER TOKEN  (set, stored in Keystore)" else "BEARER TOKEN  (not set)",
                style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
            )
            Spacer(Modifier.height(8.dp))
            BasicTextField(
                value = tokenDraft,
                onValueChange = onTokenDraft,
                singleLine = true,
                textStyle = HeimdallTypography.bodyMedium.copy(color = palette.panelInk),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.background, RoundedCornerShape(4.dp))
                    .border(1.dp, palette.surfaceEdge.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(12.dp),
                decorationBox = { inner ->
                    if (tokenDraft.isEmpty()) {
                        Text("paste token, then SAVE  (never logged)", style = HeimdallTypography.bodyMedium.copy(color = palette.dim))
                    }
                    inner()
                },
            )
            Row {
                TextButton(onClick = { onToken(tokenDraft) }) {
                    Text("SAVE TOKEN", style = HeimdallTypography.labelLarge.copy(color = palette.accent))
                }
                TextButton(onClick = { onToken(null); onTokenDraft("") }) {
                    Text("CLEAR", style = HeimdallTypography.labelLarge.copy(color = palette.muted))
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(
                "ABOUT",
                style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Heimdall OS  ${BuildConfig.VERSION_NAME}\n" +
                    "Heimdall companion  ·  Phase 1 sideload  ·  Cerberus supervisor\n" +
                    "Assistant role: Settings → Apps → Default apps → Digital assistant app.\n" +
                    "Based on stock GrapheneOS. This is not GrapheneOS and is not affiliated with the GrapheneOS project.\n\n" +
                    "Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC\n" +
                    "Apache-2.0",
                style = HeimdallTypography.bodySmall.copy(color = palette.panelInk, lineHeight = 16.sp),
            )
        }
        Spacer(Modifier.height(16.dp))
        CautionRibbon()
    }
}
