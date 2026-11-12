// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Cerberus Control: one industrial HUD, light or dark, then one of three
 * accents (six combinations). No blue. No third-party assets.
 */
enum class HeimdallVisualTheme(val id: String, val label: String) {
    CERBERUS_DARK("cerberus_dark", "CERBERUS DARK"),
    CERBERUS_LIGHT("cerberus_light", "CERBERUS LIGHT");

    val isLightHud: Boolean get() = this == CERBERUS_LIGHT

    companion object {
        fun fromId(id: String?): HeimdallVisualTheme =
            entries.firstOrNull { it.id == id } ?: CERBERUS_DARK
    }
}

enum class CerberusAccentOption(val id: String, val label: String, val swatch: Long) {
    /** Ember orange #FF4A1C. Faint glow on dark only. */
    EMBER("ember", "EMBER", 0xFFFF4A1C),
    /**
     * Sleek white/grey. Dark: white progress, white X, white/grey
     * hazard, faint cool-grey glow. Light: gunmetal / silver.
     */
    SLEEK("sleek", "SLEEK", 0xFFE8E8E8),
    /**
     * Mil speckled red: oxblood #8B1A1A, original stipple texture,
     * matte (no glow). Scan card and app tiles also take a dark-red
     * speckled fill.
     */
    MIL("mil", "MIL", 0xFF8B1A1A);

    companion object {
        fun fromId(id: String?): CerberusAccentOption =
            entries.firstOrNull { it.id == id } ?: EMBER
    }
}

val CerberusAccent = Color(0xFFFF4A1C)
val MilOxblood = Color(0xFF8B1A1A)

@Immutable
data class HeimdallPalette(
    val theme: HeimdallVisualTheme,
    val accentOption: CerberusAccentOption,
    val background: Color,
    val backgroundAlt: Color,
    val surface: Color,
    val surfaceEdge: Color,
    val frameEdge: Color,
    val panel: Color,
    val panelInk: Color,
    val fieldInk: Color,
    val ink: Color,
    val muted: Color,
    val dim: Color,
    val faint: Color,
    val accent: Color,
    val accentGlow: Color,
    val danger: Color,
    val caution: Color,
    val hazardLight: Color,
    val hazardDark: Color,
    val grid: Color,
    val scanline: Color,
    val tileShape: Shape,
    val tileCorner: Dp,
    /** Apply the mil stipple to accent fills, X tile, caution ribbon. */
    val speckled: Boolean,
    /** Scan card and app tiles also get a dark-red speckled fill (Mil only). */
    val panelSpeckled: Boolean,
    val isLightHud: Boolean,
)

private fun baseDark() = Triple(
    Color(0xFF0B0B0B), Color(0xFF101010), Color(0xFF161616),
)

fun paletteFor(
    theme: HeimdallVisualTheme,
    accent: CerberusAccentOption = CerberusAccentOption.EMBER,
): HeimdallPalette {
    val light = theme.isLightHud
    val background = if (light) Color(0xFFC5C9CE) else Color(0xFF0B0B0B)
    val backgroundAlt = if (light) Color(0xFFB4B8BD) else Color(0xFF101010)
    val surfaceDefault = Color(0xFF161616)
    val fieldInk = if (light) Color(0xFF1A1A1A) else Color(0xFFECECEC)
    val panelInk = Color(0xFFECECEC)
    val shape = RoundedCornerShape(6.dp)

    val (acc, glow, hazL, hazD, speckled, panelSpeckled, panel) = when (accent) {
        CerberusAccentOption.EMBER -> AccentBits(
            acc = Color(0xFFFF4A1C),
            glow = if (light) Color(0x00FF4A1C) else Color(0x66FF4A1C),
            hazL = Color(0xFFFF4A1C),
            hazD = Color(0xFF1A1A1A),
            speckled = false,
            panelSpeckled = false,
            panel = surfaceDefault,
        )
        CerberusAccentOption.SLEEK -> if (light) {
            AccentBits(
                acc = Color(0xFF5C6370), // gunmetal
                glow = Color.Transparent,
                hazL = Color(0xFF9AA0A8),
                hazD = Color(0xFF2A2E33),
                speckled = false,
                panelSpeckled = false,
                panel = surfaceDefault,
            )
        } else {
            AccentBits(
                acc = Color(0xFFE8E8E8),
                glow = Color(0x55B0B4B8), // faint cool-grey
                hazL = Color(0xFFE8E8E8),
                hazD = Color(0xFF4A4A4A),
                speckled = false,
                panelSpeckled = false,
                panel = surfaceDefault,
            )
        }
        CerberusAccentOption.MIL -> AccentBits(
            acc = MilOxblood,
            glow = Color.Transparent, // matte, no glow
            hazL = Color(0xFF8B1A1A),
            hazD = Color(0xFF1A0808),
            speckled = true,
            panelSpeckled = true,
            panel = if (light) Color(0xFF4A1515) else Color(0xFF2A1010),
        )
    }

    return HeimdallPalette(
        theme = theme,
        accentOption = accent,
        background = background,
        backgroundAlt = backgroundAlt,
        surface = surfaceDefault,
        surfaceEdge = Color(0xFF8A8A8A),
        frameEdge = if (light) Color(0xFF4A4A4A) else Color(0xFF5A5A5A),
        panel = panel,
        panelInk = panelInk,
        fieldInk = fieldInk,
        ink = fieldInk,
        muted = if (light) Color(0xFF4A4A4A) else Color(0xFF9A9A9A),
        dim = Color(0xFF6A6A6A),
        faint = if (light) Color(0xFF8A8A8A) else Color(0xFF3A3A3A),
        accent = acc,
        accentGlow = glow,
        danger = acc,
        caution = acc,
        hazardLight = hazL,
        hazardDark = hazD,
        grid = if (light) Color(0x22000000) else Color(0x22FFFFFF),
        scanline = if (light) Color(0x14000000) else Color(0x12FFFFFF),
        tileShape = shape,
        tileCorner = 6.dp,
        speckled = speckled,
        panelSpeckled = panelSpeckled,
        isLightHud = light,
    )
}

private data class AccentBits(
    val acc: Color,
    val glow: Color,
    val hazL: Color,
    val hazD: Color,
    val speckled: Boolean,
    val panelSpeckled: Boolean,
    val panel: Color,
)

/** Default: dark + ember, matching the original Cerberus Control mock. */
val CerberusDarkPalette = paletteFor(HeimdallVisualTheme.CERBERUS_DARK, CerberusAccentOption.EMBER)
val CerberusLightPalette = paletteFor(HeimdallVisualTheme.CERBERUS_LIGHT, CerberusAccentOption.EMBER)

val LocalPalette = staticCompositionLocalOf { CerberusDarkPalette }
val LocalVisualTheme = staticCompositionLocalOf { HeimdallVisualTheme.CERBERUS_DARK }
val LocalAccentOption = staticCompositionLocalOf { CerberusAccentOption.EMBER }
val LocalReducedMotion = staticCompositionLocalOf { false }
