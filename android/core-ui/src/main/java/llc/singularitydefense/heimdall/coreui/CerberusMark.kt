// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.min

/**
 * Reticle around an original three-headed Cerberus (left profile, center
 * facing, right profile — exactly three heads). Light variant uses the
 * orange accent as fill; dark uses off-white fill and an orange reticle
 * with a faint glow. No third-party artwork.
 */
@Composable
fun CerberusReticleMark(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    val wolf = if (palette.isLightHud) palette.accent else palette.panelInk
    val reticle = palette.accent
    val glow = palette.accentGlow
    Canvas(modifier.aspectRatio(1f).fillMaxSize()) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = min(size.width, size.height) * 0.42f
        if (!palette.isLightHud && glow.alpha > 0f) {
            drawCircle(glow, radius = r * 1.12f, center = c, style = Stroke(width = 22.dp.toPx()))
            drawCircle(glow, radius = r * 0.92f, center = c, style = Stroke(width = 10.dp.toPx()))
        }
        val stroke = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Square)
        drawCircle(reticle, radius = r, center = c, style = stroke)
        drawCircle(reticle, radius = r * 0.78f, center = c, style = Stroke(width = 2.5.dp.toPx()))
        // crosshair
        val arm = r * 1.22f
        val gap = r * 0.18f
        fun tick(a: Offset, b: Offset) = drawLine(reticle, a, b, strokeWidth = 5.dp.toPx())
        tick(Offset(c.x, c.y - arm), Offset(c.x, c.y - r + gap * 0.2f))
        tick(Offset(c.x, c.y + r - gap * 0.2f), Offset(c.x, c.y + arm))
        tick(Offset(c.x - arm, c.y), Offset(c.x - r + gap * 0.2f, c.y))
        tick(Offset(c.x + r - gap * 0.2f, c.y), Offset(c.x + arm, c.y))

        drawThreeHeads(c, r * 0.62f, wolf, Color(0xFF141414))
    }
}

private fun DrawScope.drawThreeHeads(c: Offset, r: Float, fill: Color, ink: Color) {
    val stroke = Stroke(width = r * 0.035f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    // LEFT profile (exactly head 1)
    val left = Path().apply {
        moveTo(c.x - r * 0.15f, c.y - r * 0.05f)
        lineTo(c.x - r * 0.28f, c.y - r * 0.85f) // ear
        lineTo(c.x - r * 0.42f, c.y - r * 0.20f)
        quadraticBezierTo(c.x - r * 1.05f, c.y - r * 0.10f, c.x - r * 1.05f, c.y + r * 0.20f) // snout
        quadraticBezierTo(c.x - r * 0.90f, c.y + r * 0.42f, c.x - r * 0.55f, c.y + r * 0.45f)
        quadraticBezierTo(c.x - r * 0.30f, c.y + r * 0.55f, c.x - r * 0.12f, c.y + r * 0.25f)
        close()
    }
    // RIGHT profile (exactly head 2)
    val right = Path().apply {
        moveTo(c.x + r * 0.15f, c.y - r * 0.05f)
        lineTo(c.x + r * 0.28f, c.y - r * 0.85f)
        lineTo(c.x + r * 0.42f, c.y - r * 0.20f)
        quadraticBezierTo(c.x + r * 1.05f, c.y - r * 0.10f, c.x + r * 1.05f, c.y + r * 0.20f)
        quadraticBezierTo(c.x + r * 0.90f, c.y + r * 0.42f, c.x + r * 0.55f, c.y + r * 0.45f)
        quadraticBezierTo(c.x + r * 0.30f, c.y + r * 0.55f, c.x + r * 0.12f, c.y + r * 0.25f)
        close()
    }
    // CENTER facing (exactly head 3) — drawn last, in front
    val center = Path().apply {
        // left ear
        moveTo(c.x - r * 0.38f, c.y - r * 0.15f)
        lineTo(c.x - r * 0.32f, c.y - r * 0.95f)
        lineTo(c.x - r * 0.08f, c.y - r * 0.45f)
        // right ear
        lineTo(c.x + r * 0.08f, c.y - r * 0.45f)
        lineTo(c.x + r * 0.32f, c.y - r * 0.95f)
        lineTo(c.x + r * 0.38f, c.y - r * 0.15f)
        quadraticBezierTo(c.x + r * 0.55f, c.y + r * 0.10f, c.x + r * 0.40f, c.y + r * 0.55f)
        quadraticBezierTo(c.x, c.y + r * 0.95f, c.x - r * 0.40f, c.y + r * 0.55f)
        quadraticBezierTo(c.x - r * 0.55f, c.y + r * 0.10f, c.x - r * 0.38f, c.y - r * 0.15f)
        close()
    }
    drawPath(left, fill, style = Fill)
    drawPath(left, ink, style = stroke)
    drawPath(right, fill, style = Fill)
    drawPath(right, ink, style = stroke)
    drawPath(center, fill, style = Fill)
    drawPath(center, ink, style = stroke)
    // eyes (center two, profiles one each)
    val eye = ink
    drawCircle(eye, r * 0.045f, Offset(c.x - r * 0.16f, c.y - r * 0.02f))
    drawCircle(eye, r * 0.045f, Offset(c.x + r * 0.16f, c.y - r * 0.02f))
    drawCircle(eye, r * 0.035f, Offset(c.x - r * 0.72f, c.y + r * 0.02f))
    drawCircle(eye, r * 0.035f, Offset(c.x + r * 0.72f, c.y + r * 0.02f))
}
