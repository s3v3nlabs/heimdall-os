
// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PanelShape = RoundedCornerShape(8.dp)

fun Modifier.cerberusScanlines(): Modifier = this.drawWithContent {
    drawContent()
    val palette = this // draw env
    val step = 4.dp.toPx()
    val line = 1.dp.toPx()
    var y = 0f
    val c = Color.Black.copy(alpha = 0.06f)
    while (y < size.height) {
        drawRect(c, topLeft = Offset(0f, y), size = Size(size.width, line))
        y += step
    }
}

fun DrawScope.drawHazardStripes(
    rect: Rect,
    colorA: Color,
    colorB: Color,
    stripe: Float,
) {
    clipRect(rect.left, rect.top, rect.right, rect.bottom) {
        var x = rect.left - rect.height
        var flip = true
        while (x < rect.right + rect.height) {
            val path = Path().apply {
                moveTo(x, rect.top)
                lineTo(x + stripe, rect.top)
                lineTo(x + stripe + rect.height, rect.bottom)
                lineTo(x + rect.height, rect.bottom)
                close()
            }
            drawPath(path, if (flip) colorA else colorB)
            flip = !flip
            x += stripe
        }
    }
}

/** Radial rings painted on the field (right/center), grayscale, no blue. */
@Composable
fun RadialRingsBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Canvas(modifier.fillMaxSize()) {
        val cx = size.width * 0.78f
        val cy = size.height * 0.38f
        val maxR = size.maxDimension * 0.95f
        val ring = palette.frameEdge.copy(alpha = if (palette.isLightHud) 0.22f else 0.28f)
        var r = maxR * 0.12f
        var i = 0
        while (r < maxR) {
            drawCircle(ring, radius = r, center = Offset(cx, cy), style = Stroke(width = 1.dp.toPx()))
            // tick marks on every other ring
            if (i % 2 == 0) {
                val ticks = 24
                for (t in 0 until ticks) {
                    val a = (Math.PI * 2.0 * t / ticks).toFloat()
                    val inner = r - 6.dp.toPx()
                    drawLine(
                        ring,
                        Offset(cx + inner * kotlin.math.cos(a), cy + inner * kotlin.math.sin(a)),
                        Offset(cx + r * kotlin.math.cos(a), cy + r * kotlin.math.sin(a)),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
            r += size.minDimension * 0.11f
            i++
        }
    }
}

/** Vertical real-digit strip (timestamp or hash), never fictional decoration numbers. */
@Composable
fun SideNumberStrip(text: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(
        modifier
            .width(16.dp)
            .fillMaxHeight()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        text.forEach { ch ->
            Text(
                ch.toString(),
                style = HeimdallTypography.labelSmall.copy(
                    color = palette.dim,
                    fontSize = 8.sp,
                    letterSpacing = 0.sp,
                ),
            )
        }
    }
}

@Composable
fun FcnPanel(
    fcn: String,
    serial: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    headerAction: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalPalette.current
    Box(
        modifier
            .clip(PanelShape)
            .background(palette.panel)
            .milSpeckle(palette.panelSpeckled)
            .border(1.dp, palette.surfaceEdge.copy(alpha = 0.55f), PanelShape),
    ) {
        Column(Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        fcn,
                        style = HeimdallTypography.labelMedium.copy(
                            color = palette.panelInk,
                            letterSpacing = 1.5.sp,
                        ),
                    )
                    if (serial.isNotBlank()) {
                        Text(
                            serial,
                            style = HeimdallTypography.labelSmall.copy(color = palette.accent, fontSize = 8.sp),
                        )
                    }
                }
                // Trailing slot sits in the header row (clear of the 36.dp hazard corner).
                headerAction?.invoke()
            }
            if (title != null) {
                Text(
                    title,
                    style = HeimdallTypography.titleLarge.copy(
                        color = palette.panelInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            content()
        }
        // hazard-stripe corner, top-right
        Canvas(
            Modifier
                .align(Alignment.TopEnd)
                .size(36.dp, 16.dp),
        ) {
            drawHazardStripes(
                Rect(0f, 0f, size.width, size.height),
                palette.hazardLight,
                palette.hazardDark,
                6.dp.toPx(),
            )
        }
    }
}

@Composable
fun BarcodeStrip(payload: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Canvas(
        modifier
            .fillMaxWidth()
            .height(28.dp),
    ) {
        // Original Code-39-style marks derived from the payload — not a third-party glyph.
        val digest = payload.toByteArray(Charsets.UTF_8)
        if (digest.isEmpty()) return@Canvas
        var x = 0f
        val h = size.height
        val unit = (size.width / (digest.size * 8f)).coerceAtLeast(1.2f)
        var i = 0
        while (x < size.width) {
            val b = digest[i % digest.size].toInt() and 0xFF
            val bit = (b shr (i % 8)) and 1
            val wide = ((b shr ((i + 3) % 8)) and 1) == 1
            val w = unit * if (wide) 2.2f else 1f
            if (bit == 1) {
                drawRect(palette.panelInk, topLeft = Offset(x, 0f), size = Size(w, h))
            }
            x += w + unit * 0.6f
            i++
        }
    }
}

@Composable
fun CautionRibbon(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(palette.accent)
                .milSpeckle(palette.speckled),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val band = size.width * 0.18f
                drawHazardStripes(
                    Rect(0f, 0f, band, size.height),
                    palette.hazardDark,
                    palette.hazardLight,
                    8.dp.toPx(),
                )
                drawHazardStripes(
                    Rect(size.width - band, 0f, size.width, size.height),
                    palette.hazardDark,
                    palette.hazardLight,
                    8.dp.toPx(),
                )
            }
            Text(
                "▲  CAUTION  ▲",
                style = HeimdallTypography.titleLarge.copy(
                    color = Color(0xFF1A1A1A),
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp,
                    fontSize = 13.sp,
                ),
                modifier = Modifier.align(Alignment.Center),
            )
        }
        Text(
            "This is a launcher skin on stock GrapheneOS. It does not replace Verified " +
                "Boot or the system lock. Hazard stripes are decorative. You choose the default home app.",
            style = HeimdallTypography.labelSmall.copy(
                color = palette.muted,
                fontSize = 8.sp,
                letterSpacing = 0.4.sp,
            ),
            modifier = Modifier.padding(top = 6.dp, start = 16.dp, end = 16.dp),
        )
    }
}

/** HEIMDALL // CERBERUS terminal card — real boot state only. */
@Composable
fun HeimdallTerminalCard(
    verifiedBoot: String,
    bootloader: String,
    hashBits: String,
    modifier: Modifier = Modifier,
    onMenu: () -> Unit = {},
) {
    val palette = LocalPalette.current
    FcnPanel(
        fcn = "HEIMDALL // CERBERUS",
        serial = "",
        modifier = modifier,
        title = null,
        headerAction = {
            // End padding clears the 36×16.dp hazard-stripe corner painted on the panel.
            Text(
                "☰",
                color = palette.panelInk,
                fontSize = 16.sp,
                modifier = Modifier
                    .clickable(onClick = onMenu)
                    .padding(start = 8.dp, end = 28.dp, top = 2.dp, bottom = 2.dp),
            )
        },
    ) {
        Spacer(Modifier.height(6.dp))
        Text(
            "VERIFIED BOOT: $verifiedBoot",
            style = HeimdallTypography.bodyMedium.copy(color = palette.panelInk, letterSpacing = 1.sp),
        )
        Text(
            "BOOTLOADER: $bootloader",
            style = HeimdallTypography.bodyMedium.copy(color = palette.panelInk, letterSpacing = 1.sp),
        )
        if (hashBits.isNotBlank()) {
            Text(
                hashBits,
                style = HeimdallTypography.labelSmall.copy(
                    color = palette.dim,
                    fontSize = 8.sp,
                    letterSpacing = 1.sp,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp),
            )
        }
    }
}

data class ScanProgress(
    val running: Boolean,
    val done: Int,
    val total: Int,
    val waveform: List<Float>,
) {
    val fraction: Float?
        get() = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else null
    val headline: String
        get() = when {
            total <= 0 && !running -> "UNAVAILABLE"
            total <= 0 && running -> "SCANNING"
            else -> "$done / $total PACKAGES"
        }
    val percentLabel: String
        get() = fraction?.let { "${(it * 100).toInt()}%" } ?: "UNAVAILABLE"
}

@Composable
fun IntegrityScanCard(
    scan: ScanProgress,
    serial: String,
    buttons: List<Pair<String, () -> Unit>>,
    barcodePayload: String,
    modifier: Modifier = Modifier,
    buttonCodes: List<String> = emptyList(),
) {
    val palette = LocalPalette.current
    FcnPanel(
        fcn = "FCN-09",
        serial = serial,
        modifier = modifier,
        title = "INTEGRITY SCAN",
    ) {
        Row(
            Modifier.fillMaxWidth().padding(top = 2.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                scan.headline,
                style = HeimdallTypography.labelSmall.copy(color = palette.muted),
                modifier = Modifier.weight(1f),
            )
            Text(
                scan.percentLabel,
                style = HeimdallTypography.labelMedium.copy(color = palette.panelInk),
            )
        }
        // progress — empty + UNAVAILABLE already labeled when fraction is null
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .background(Color(0xFF2A2A2A), RoundedCornerShape(1.dp)),
        ) {
            val f = scan.fraction
            if (f != null) {
                Box(
                    Modifier
                        .fillMaxWidth(f)
                        .height(5.dp)
                        .background(palette.accent),
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        // waveform grid
        Box(
            Modifier
                .fillMaxWidth()
                .height(64.dp)
                .border(1.dp, palette.faint)
                .padding(2.dp),
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val g = palette.faint
                for (i in 1..3) {
                    val y = size.height * i / 4f
                    drawLine(g, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
                }
                for (i in 1..5) {
                    val x = size.width * i / 6f
                    drawLine(g, Offset(x, 0f), Offset(x, size.height), 1.dp.toPx())
                }
                val pts = scan.waveform
                if (pts.size >= 2) {
                    val min = pts.min()
                    val max = pts.max().coerceAtLeast(min + 1e-4f)
                    val step = size.width / (pts.size - 1)
                    var prev = Offset(0f, size.height - (pts[0] - min) / (max - min) * size.height)
                    for (i in 1 until pts.size) {
                        val next = Offset(
                            step * i,
                            size.height - (pts[i] - min) / (max - min) * size.height,
                        )
                        drawLine(palette.panelInk, prev, next, 1.6.dp.toPx())
                        prev = next
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        val rows = buttons.chunked(2)
        rows.forEachIndexed { ri, row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEachIndexed { ci, (label, onClick) ->
                    val idx = ri * 2 + ci
                    val code = buttonCodes.getOrNull(idx) ?: serialOf(label)
                    FolderTabButton(
                        code = code,
                        label = label,
                        modifier = Modifier.weight(1f),
                        onClick = onClick,
                    )
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
            Spacer(Modifier.height(6.dp))
        }
        BarcodeStrip(barcodePayload, Modifier.padding(top = 2.dp))
    }
}

@Composable
fun FolderTabButton(
    code: String,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    Box(
        modifier
            .height(40.dp)
            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 10.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
            .background(Color(0xFF1C1C1C))
            .border(1.dp, palette.surfaceEdge.copy(alpha = 0.5f), RoundedCornerShape(topStart = 6.dp, topEnd = 10.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Column {
            Text(code, style = HeimdallTypography.labelSmall.copy(color = palette.dim, fontSize = 7.sp))
            Text(
                label.uppercase(),
                style = HeimdallTypography.labelLarge.copy(color = palette.panelInk, fontSize = 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun FcnAppTile(
    fcn: String,
    serial: String,
    label: String,
    painter: Painter?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = LocalPalette.current
    Box(
        modifier
            .aspectRatio(1f)
            .clip(PanelShape)
            .background(palette.panel)
            .milSpeckle(palette.panelSpeckled)
            .border(1.dp, palette.surfaceEdge.copy(alpha = 0.5f), PanelShape)
            .clickable(onClick = onClick),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(fcn, style = HeimdallTypography.labelSmall.copy(color = palette.panelInk, fontSize = 8.sp))
                    Text(serial, style = HeimdallTypography.labelSmall.copy(color = palette.accent, fontSize = 7.sp))
                }
            }
            Spacer(Modifier.weight(1f))
            if (painter != null) {
                Image(
                    painter = painter,
                    contentDescription = label,
                    modifier = Modifier.size(28.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                label.uppercase(),
                style = HeimdallTypography.labelMedium.copy(color = palette.panelInk, fontSize = 8.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Canvas(
            Modifier
                .align(Alignment.BottomEnd)
                .size(22.dp, 14.dp),
        ) {
            // folded corner with hazard stripes
            val path = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width, 0f)
                lineTo(size.width, size.height)
                close()
            }
            clipPath(path) {
                drawHazardStripes(
                    Rect(0f, 0f, size.width, size.height),
                    palette.hazardLight,
                    palette.hazardDark,
                    5.dp.toPx(),
                )
            }
        }
    }
}

/** Red-orange X accent tile with corner brackets. */
@Composable
fun AbortTile(modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LocalPalette.current
    Box(
        modifier
            .aspectRatio(1f)
            .clip(PanelShape)
            .background(palette.panel)
            .milSpeckle(palette.speckled)
            .clickable(onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize().padding(10.dp)) {
            val s = 10.dp.toPx()
            val st = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Square)
            val c = palette.panelInk
            // corner brackets
            drawLine(c, Offset(0f, s), Offset(0f, 0f), st.width)
            drawLine(c, Offset(0f, 0f), Offset(s, 0f), st.width)
            drawLine(c, Offset(size.width - s, 0f), Offset(size.width, 0f), st.width)
            drawLine(c, Offset(size.width, 0f), Offset(size.width, s), st.width)
            drawLine(c, Offset(size.width, size.height - s), Offset(size.width, size.height), st.width)
            drawLine(c, Offset(size.width, size.height), Offset(size.width - s, size.height), st.width)
            drawLine(c, Offset(s, size.height), Offset(0f, size.height), st.width)
            drawLine(c, Offset(0f, size.height), Offset(0f, size.height - s), st.width)
            // X
            val inset = size.minDimension * 0.28f
            val xs = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Square, join = StrokeJoin.Miter)
            drawLine(palette.accent, Offset(inset, inset), Offset(size.width - inset, size.height - inset), xs.width)
            drawLine(palette.accent, Offset(size.width - inset, inset), Offset(inset, size.height - inset), xs.width)
        }
    }
}
