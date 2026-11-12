// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import llc.singularitydefense.heimdall.coreui.CautionRibbon
import llc.singularitydefense.heimdall.coreui.CerberusAccentOption
import llc.singularitydefense.heimdall.coreui.FcnPanel
import llc.singularitydefense.heimdall.coreui.HeimdallTypography
import llc.singularitydefense.heimdall.coreui.HeimdallVisualTheme
import llc.singularitydefense.heimdall.coreui.LocalPalette
import llc.singularitydefense.heimdall.coreui.ThemeAccentPicker
import llc.singularitydefense.heimdall.coreui.serialOf
import llc.singularitydefense.heimdall.launcher.BuildConfig
import llc.singularitydefense.heimdall.launcher.OperatorSettings

@Composable
fun SettingsScreen(
    settings: OperatorSettings,
    onTheme: (HeimdallVisualTheme) -> Unit,
    onAccent: (CerberusAccentOption) -> Unit,
    onHubUrl: (String) -> Unit,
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
            Text("← HOME", style = HeimdallTypography.labelLarge.copy(color = palette.accent))
        }
        FcnPanel(
            fcn = "FCN-00",
            serial = serialOf("settings"),
            title = "OPERATOR SETTINGS",
            modifier = Modifier.fillMaxWidth(),
        ) {
            Spacer(Modifier.height(12.dp))
            ThemeAccentPicker(
                theme = settings.theme,
                accent = settings.accent,
                onTheme = onTheme,
                onAccent = onAccent,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "COMMAND HUB URL",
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
                        Text(
                            "https://  (empty: hub tiles stay closed)",
                            style = HeimdallTypography.bodyMedium.copy(color = palette.dim),
                        )
                    }
                    inner()
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "HTTPS only. VAULT / AUDIT / COMPUTE / MAP / COMMS append the documented paths. The bearer token, if any, lives in the companion Keystore — not here.",
                style = HeimdallTypography.labelSmall.copy(color = palette.dim),
            )
            Spacer(Modifier.height(18.dp))
            Text(
                "ABOUT",
                style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Heimdall OS  ${BuildConfig.VERSION_NAME}\n" +
                    "BlackFrame launcher  ·  Phase 1 sideload\n" +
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
