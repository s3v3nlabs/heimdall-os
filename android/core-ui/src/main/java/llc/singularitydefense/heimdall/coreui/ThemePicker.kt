// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Light/Dark + Ember/Sleek/Mil picker — six combinations. */
@Composable
fun ThemeAccentPicker(
    theme: HeimdallVisualTheme,
    accent: CerberusAccentOption,
    onTheme: (HeimdallVisualTheme) -> Unit,
    onAccent: (CerberusAccentOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Column(modifier.fillMaxWidth()) {
        Text(
            "FIELD",
            style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeimdallVisualTheme.entries.forEach { opt ->
                val selected = opt == theme
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (selected) palette.panel else palette.backgroundAlt)
                        .border(
                            1.dp,
                            if (selected) palette.accent else palette.surfaceEdge.copy(alpha = 0.5f),
                            RoundedCornerShape(6.dp),
                        )
                        .clickable { onTheme(opt) }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        if (opt.isLightHud) "LIGHT" else "DARK",
                        style = HeimdallTypography.labelLarge.copy(
                            color = if (selected) palette.accent else palette.fieldInk,
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "ACCENT",
            style = HeimdallTypography.labelMedium.copy(color = palette.muted, letterSpacing = 2.sp),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CerberusAccentOption.entries.forEach { opt ->
                val selected = opt == accent
                val swatch = Color(opt.swatch)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(palette.panel)
                        .border(
                            1.dp,
                            if (selected) swatch else palette.surfaceEdge.copy(alpha = 0.5f),
                            RoundedCornerShape(6.dp),
                        )
                        .clickable { onAccent(opt) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(swatch)
                            .then(if (opt == CerberusAccentOption.MIL) Modifier.milSpeckle(true) else Modifier)
                            .border(1.dp, palette.surfaceEdge.copy(alpha = 0.4f), RoundedCornerShape(3.dp)),
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        opt.label,
                        style = HeimdallTypography.labelLarge.copy(
                            color = if (selected) swatch else palette.panelInk,
                            fontSize = 11.sp,
                        ),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val caption = when (accent) {
            CerberusAccentOption.EMBER -> "Ember #FF4A1C. Faint glow on dark only."
            CerberusAccentOption.SLEEK ->
                if (theme.isLightHud) "Sleek gunmetal / silver, matte."
                else "Sleek white/grey, faint cool-grey glow."
            CerberusAccentOption.MIL -> "Mil oxblood #8B1A1A, stippled, matte, no glow."
        }
        Text(caption, style = HeimdallTypography.labelSmall.copy(color = palette.dim))
        Spacer(Modifier.width(1.dp))
    }
}
