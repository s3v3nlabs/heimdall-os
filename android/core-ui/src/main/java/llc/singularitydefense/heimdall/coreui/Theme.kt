// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import android.app.Activity
import android.provider.Settings
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        val duration = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        )
        val transition = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1f,
        )
        duration == 0f || transition == 0f
    }
}

@Composable
fun HeimdallTheme(
    theme: HeimdallVisualTheme = HeimdallVisualTheme.CERBERUS_DARK,
    accent: CerberusAccentOption = CerberusAccentOption.EMBER,
    content: @Composable () -> Unit,
) {
    val palette = paletteFor(theme, accent)
    val reduced = rememberReducedMotion()
    val accentColor = palette.accent
    val colorScheme = if (palette.isLightHud) {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = palette.panel,
            onSecondary = palette.panelInk,
            background = palette.background,
            onBackground = palette.fieldInk,
            surface = palette.surface,
            onSurface = palette.panelInk,
            outline = palette.surfaceEdge,
            error = accentColor,
            onError = Color.White,
        )
    } else {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            secondary = palette.panelInk,
            onSecondary = palette.background,
            background = palette.background,
            onBackground = palette.fieldInk,
            surface = palette.surface,
            onSurface = palette.panelInk,
            surfaceVariant = palette.surface,
            onSurfaceVariant = palette.muted,
            outline = palette.surfaceEdge,
            outlineVariant = palette.frameEdge,
            error = accentColor,
            onError = Color.White,
            inversePrimary = accentColor,
            inverseSurface = palette.panelInk,
            inverseOnSurface = palette.background,
            scrim = Color.Black,
        )
    }
    val sharp = RoundedCornerShape(6.dp)
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(2.dp),
        small = sharp,
        medium = sharp,
        large = RoundedCornerShape(8.dp),
        extraLarge = RoundedCornerShape(8.dp),
    )
    val selection = TextSelectionColors(
        handleColor = accentColor,
        backgroundColor = accentColor.copy(alpha = 0.35f),
    )

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = palette.background.toArgb()
                window.navigationBarColor = palette.background.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = palette.isLightHud
                    isAppearanceLightNavigationBars = palette.isLightHud
                }
            }
        }
    }

    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalVisualTheme provides theme,
        LocalAccentOption provides accent,
        LocalReducedMotion provides reduced,
        LocalTextSelectionColors provides selection,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HeimdallTypography,
            shapes = shapes,
            content = content,
        )
    }
}
