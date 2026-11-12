// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.res.imageResource

/**
 * Original tileable spray-paint stipple (`R.drawable.speckle_mil`).
 * Used by the Mil accent on caution ribbon, X tile, accent fills,
 * and (when panelSpeckled) the scan card and app tiles. Matte, no glow.
 */
@Composable
fun Modifier.milSpeckle(enabled: Boolean = LocalPalette.current.speckled): Modifier {
    if (!enabled) return this
    val image = ImageBitmap.imageResource(id = R.drawable.speckle_mil)
    val shader = remember(image) { ImageShader(image, TileMode.Repeated, TileMode.Repeated) }
    return this.drawWithCache {
        val paint = Paint().apply {
            this.shader = shader
            this.alpha = 0.88f
        }
        onDrawWithContent {
            drawContent()
            drawIntoCanvas { canvas ->
                canvas.drawRect(Rect(Offset.Zero, size), paint)
            }
        }
    }
}
