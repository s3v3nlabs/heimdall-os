// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.launcher.ui

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import llc.singularitydefense.heimdall.coreui.FcnAppTile
import llc.singularitydefense.heimdall.coreui.HeimdallTypography
import llc.singularitydefense.heimdall.coreui.LocalPalette
import llc.singularitydefense.heimdall.coreui.fcnCode
import llc.singularitydefense.heimdall.launcher.LaunchableApp

@Composable
fun rememberDrawablePainter(drawable: Drawable?): Painter? {
    if (drawable == null) return null
    val bmp = remember(drawable) {
        try {
            val w = drawable.intrinsicWidth.coerceAtLeast(1)
            val h = drawable.intrinsicHeight.coerceAtLeast(1)
            drawable.toBitmap(w, h).asImageBitmap()
        } catch (_: Throwable) {
            null
        }
    } ?: return null
    return BitmapPainter(bmp)
}

@Composable
fun AppDrawer(
    apps: List<LaunchableApp>,
    query: String,
    onQuery: (String) -> Unit,
    onLaunch: (LaunchableApp) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalPalette.current
    val filtered = remember(apps, query) {
        val q = query.trim()
        if (q.isEmpty()) apps
        else apps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
    }
    Column(
        modifier
            .fillMaxSize()
            .background(palette.background)
            .padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) {
                Text("← HOME", style = HeimdallTypography.labelLarge.copy(color = palette.accent))
            }
            Text(
                "APPS  ${filtered.size}" + if (apps.isEmpty()) "  UNAVAILABLE" else "",
                style = HeimdallTypography.labelLarge.copy(color = palette.fieldInk),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            textStyle = HeimdallTypography.bodyMedium.copy(color = palette.fieldInk),
            cursorBrush = SolidColor(palette.accent),
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.panel, RoundedCornerShape(4.dp))
                .border(1.dp, palette.surfaceEdge.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                .padding(10.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text("FILTER", style = HeimdallTypography.bodyMedium.copy(color = palette.dim))
                }
                inner()
            },
        )
        Spacer(Modifier.height(10.dp))
        if (filtered.isEmpty()) {
            Text(
                if (apps.isEmpty()) "UNAVAILABLE" else "NO MATCH",
                style = HeimdallTypography.bodyLarge.copy(color = palette.muted),
                modifier = Modifier.padding(24.dp),
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                itemsIndexed(filtered, key = { _, a -> a.packageName + "/" + a.activityName }) { idx, app ->
                    val painter = rememberDrawablePainter(app.icon)
                    FcnAppTile(
                        fcn = fcnCode(idx + 21),
                        serial = app.serial,
                        label = app.label,
                        painter = painter,
                        onClick = { onLaunch(app) },
                    )
                }
            }
        }
    }
}
