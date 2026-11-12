// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** 1s step-end blinking block cursor. Stays solid when reduced motion is on. */
@Composable
fun BlockCursor(
    modifier: Modifier = Modifier,
    width: Dp = 14.dp,
    height: Dp = 36.dp,
    color: Color = Color.White,
) {
    val reduced = LocalReducedMotion.current
    var on by remember { mutableStateOf(true) }
    LaunchedEffect(reduced) {
        if (reduced) {
            on = true
            return@LaunchedEffect
        }
        while (true) {
            on = true
            delay(500)
            on = false
            delay(500)
        }
    }
    Box(
        modifier
            .width(width)
            .height(height)
            .background(if (on) color else Color.Transparent),
    )
}

@Composable
fun OperatorClock(
    epochMs: Long,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 72.sp,
) {
    val palette = LocalPalette.current
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = formatLocalClock(epochMs).substringBeforeLast(":").let {
                // HH:mm — the matte home mock uses hours and minutes, no seconds
                formatLocalClock(epochMs).take(5)
            },
            style = HeimdallTypography.displayLarge.copy(
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = palette.ink,
                letterSpacing = 1.sp,
            ),
        )
        Spacer(Modifier.width(6.dp))
        BlockCursor(height = fontSize.value.dp * 0.72f, width = (fontSize.value * 0.28f).dp, color = palette.ink)
    }
}

@Composable
fun ClassificationBar(
    text: String = "CLASSIFIED // EYES ONLY",
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .border(1.dp, palette.ink.copy(alpha = 0.30f), RectangleShape)
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = HeimdallTypography.labelMedium.copy(
                color = palette.muted,
                letterSpacing = 4.sp,
            ),
        )
    }
}

@Composable
fun TimestampFooter(epochMs: Long, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Text(
        text = "TIMESTAMP: ${formatUtc(epochMs)}",
        style = HeimdallTypography.labelMedium.copy(color = palette.faint, letterSpacing = 2.sp),
        modifier = modifier.fillMaxWidth().padding(vertical = 8.dp),
    )
}

@Composable
fun StatusBadge(label: String, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Text(
        text = "[$label]",
        style = HeimdallTypography.labelMedium.copy(color = palette.ink, letterSpacing = 2.sp),
        modifier = modifier
            .border(1.dp, palette.ink, RectangleShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

/**
 * Operator-deck tile: frosted matte squircle + bold emblem + label.
 * [subtitle] is only shown when it is real descriptive text, never a fake figure.
 */
@Composable
fun MatteTile(
    label: String,
    iconRes: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    val palette = LocalPalette.current
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        FrostedGlass(
            modifier = Modifier
                .fillMaxWidth()
                .height(88.dp),
            onClick = onClick,
        ) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = label,
                modifier = Modifier.size(56.dp),
                colorFilter = null,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = label.uppercase(),
            style = HeimdallTypography.labelLarge.copy(color = palette.ink, letterSpacing = 2.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun FrostedSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "search vault",
    onSubmit: () -> Unit = {},
) {
    val palette = LocalPalette.current
    FrostedGlass(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        corner = 16.dp,
        bloom = true,
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                ">",
                style = HeimdallTypography.bodyLarge.copy(
                    color = palette.ink,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                ),
            )
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = palette.ink,
                    ),
                    cursorBrush = SolidColor(Color.Transparent), // we draw a block cursor
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (value.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            placeholder,
                            style = HeimdallTypography.bodyLarge.copy(color = palette.dim, fontSize = 14.sp),
                        )
                        Spacer(Modifier.width(2.dp))
                        BlockCursor(width = 8.dp, height = 16.dp, color = palette.ink)
                    }
                } else {
                    // trailing block cursor after the text is handled by the field's caret;
                    // show a block at the end for the portal look when focused
                }
            }
        }
    }
}

@Composable
fun Sparkline(
    points: List<Float>,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
) {
    val palette = LocalPalette.current
    Canvas(modifier) {
        if (points.size < 2) {
            val y = size.height / 2f
            drawLine(palette.faint, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
            return@Canvas
        }
        val min = points.min()
        val max = points.max().coerceAtLeast(min + 0.0001f)
        val step = size.width / (points.size - 1)
        var prev = Offset(0f, size.height - ((points[0] - min) / (max - min)) * size.height)
        for (i in 1 until points.size) {
            val x = step * i
            val y = size.height - ((points[i] - min) / (max - min)) * size.height
            val next = Offset(x, y)
            drawLine(color, prev, next, strokeWidth = 1.5.dp.toPx())
            prev = next
        }
    }
}

@Composable
fun Glyph(res: Int, modifier: Modifier = Modifier, contentDescription: String? = null) {
    Image(
        painter = painterResource(res),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
