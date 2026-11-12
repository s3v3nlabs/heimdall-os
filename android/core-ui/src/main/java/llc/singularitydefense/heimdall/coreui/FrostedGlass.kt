// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Frosted matte-glass pane used by the Black Aurora dark theme.
 *
 * Layers, back to front:
 *  1. Floating shadow
 *  2. Soft white bloom, blurred with [RenderEffect] on API 31+
 *  3. Semi-transparent radial fill (luminous white → charcoal)
 *  4. Thin bright rim
 *  5. Inset see-through inner pane
 *  6. Sharp content (emblems, text) — never blurred
 *
 * The bloom and optional backdrop use `android.graphics.RenderEffect.createBlurEffect`.
 * Kuze does not use this treatment.
 */
@Composable
fun FrostedGlass(
    modifier: Modifier = Modifier,
    corner: Dp = LocalPalette.current.tileCorner,
    bloom: Boolean = true,
    onClick: (() -> Unit)? = null,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val shape = RoundedCornerShape(corner)
    val clickable = if (onClick != null) {
        Modifier.clickable(
            indication = null,
            interactionSource = remember { MutableInteractionSource() },
            onClick = onClick,
        )
    } else Modifier

    Box(modifier.then(clickable)) {
        if (bloom && false /* unused leftover; Cerberus Control is the shipped look */) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = 1.14f
                        scaleY = 1.14f
                        alpha = if (reduced) 0.25f else 0.55f
                        compositingStrategy = CompositingStrategy.Offscreen
                        if (Build.VERSION.SDK_INT >= 31) {
                            renderEffect = RenderEffect
                                .createBlurEffect(32f, 32f, Shader.TileMode.CLAMP)
                                .asComposeRenderEffect()
                        }
                    }
                    .background(Color.White.copy(alpha = 0.30f), shape),
            )
        }

        Box(
            Modifier
                .matchParentSize()
                .shadow(
                    elevation = 18.dp,
                    shape = shape,
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.85f),
                    spotColor = Color.Black.copy(alpha = 0.90f),
                )
                .clip(shape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.32f),
                            Color(0xFFC4C4C4).copy(alpha = 0.16f),
                            Color(0xFF1A1A1A).copy(alpha = 0.48f),
                        ),
                    ),
                    shape,
                )
                .border(1.dp, Color.White.copy(alpha = 0.78f), shape),
        )

        // Inner layered pane
        Box(
            Modifier
                .matchParentSize()
                .padding(3.dp)
                .clip(shape)
                .background(Color.White.copy(alpha = 0.05f), shape)
                .border(0.6.dp, Color.White.copy(alpha = 0.22f), shape),
        )

        Box(
            Modifier.fillMaxSize(),
            contentAlignment = contentAlignment,
            content = content,
        )
    }
}

/** Soft grayscale aurora blob behind the operator deck, blurred with RenderEffect. */
@Composable
fun MatteAuroraBackdrop(modifier: Modifier = Modifier) {
    val reduced = LocalReducedMotion.current
    Box(
        modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = 0.85f
                compositingStrategy = CompositingStrategy.Offscreen
                if (Build.VERSION.SDK_INT >= 31) {
                    val r = if (reduced) 24f else 96f
                    renderEffect = RenderEffect
                        .createBlurEffect(r, r * 1.4f, Shader.TileMode.CLAMP)
                        .asComposeRenderEffect()
                }
            }
            .drawBehind {
                val w = size.width
                val h = size.height
                drawRect(Color.Black)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent,
                        ),
                        center = Offset(w * 0.78f, h * 0.10f),
                        radius = w * 0.7f,
                    ),
                )
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = h * 0.55f,
                    ),
                )
            },
    )
}

/** Static scanlines in white-alpha. Drawn in the draw phase so they do not steal clicks. */
fun Modifier.matteScanlines(alpha: Float = 0.03f): Modifier = this.drawBehind {
    val step = 4.dp.toPx()
    val line = 2.dp.toPx()
    val c = Color.White.copy(alpha = alpha)
    var y = 0f
    while (y < size.height) {
        drawRect(c, topLeft = Offset(0f, y), size = Size(size.width, line))
        y += step
    }
}
