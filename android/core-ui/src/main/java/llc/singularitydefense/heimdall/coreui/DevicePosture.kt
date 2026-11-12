// SPDX-License-Identifier: Apache-2.0
// Copyright 2026 Christian Wilford (s3v3n), Founder, Singular/ty Defense Solutions, LLC
package llc.singularitydefense.heimdall.coreui

import android.app.Activity
import android.graphics.Rect as AndroidRect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import androidx.window.layout.WindowLayoutInfo
import androidx.window.layout.WindowMetricsCalculator

enum class WidthClass { COMPACT, MEDIUM, EXPANDED }

data class HeimdallPosture(
    val widthClass: WidthClass,
    val widthDp: Dp,
    val heightDp: Dp,
    val foldingFeature: FoldingFeature?,
) {
    val isTabletop: Boolean
        get() = foldingFeature?.state == FoldingFeature.State.HALF_OPENED &&
            foldingFeature?.orientation == FoldingFeature.Orientation.HORIZONTAL

    val isBook: Boolean
        get() = foldingFeature?.state == FoldingFeature.State.HALF_OPENED &&
            foldingFeature?.orientation == FoldingFeature.Orientation.VERTICAL

    val isSeparating: Boolean
        get() = foldingFeature?.isSeparating == true

    val isFlatOpen: Boolean
        get() = foldingFeature?.state == FoldingFeature.State.FLAT && isSeparating

    /** Two-pane on Pixel Fold inner screen, Pixel 9/10 Pro Fold, and Pixel Tablet. */
    val useTwoPane: Boolean
        get() = widthClass == WidthClass.EXPANDED || isSeparating || isBook

    val hingeBounds: AndroidRect?
        get() = foldingFeature?.bounds

    val postureLabel: String
        get() = when {
            isTabletop -> "TABLETOP"
            isBook -> "BOOK"
            isFlatOpen -> "UNFOLDED"
            foldingFeature != null -> "FOLDED"
            widthClass == WidthClass.EXPANDED -> "EXPANDED"
            widthClass == WidthClass.MEDIUM -> "MEDIUM"
            else -> "COVER"
        }
}

@Composable
fun rememberHeimdallPosture(): HeimdallPosture {
    val context = LocalContext.current
    val activity = context as? Activity
    val density = LocalDensity.current
    val tracker = remember(context) { WindowInfoTracker.getOrCreate(context) }
    val layout: State<WindowLayoutInfo> = if (activity != null) {
        remember(tracker, activity) { tracker.windowLayoutInfo(activity) }
            .collectAsState(initial = WindowLayoutInfo(emptyList()))
    } else {
        remember { object : State<WindowLayoutInfo> {
            override val value = WindowLayoutInfo(emptyList())
        } }
    }
    val fold = layout.value.displayFeatures.filterIsInstance<FoldingFeature>().firstOrNull()
    val metrics = remember(activity, layout.value) {
        if (activity != null) {
            WindowMetricsCalculator.getOrCreate().computeCurrentWindowMetrics(activity)
        } else null
    }
    val widthPx = metrics?.bounds?.width() ?: 0
    val heightPx = metrics?.bounds?.height() ?: 0
    val widthDp = with(density) { widthPx.toDp() }
    val heightDp = with(density) { heightPx.toDp() }
    val widthClass = when {
        widthDp < 600.dp -> WidthClass.COMPACT
        widthDp < 840.dp -> WidthClass.MEDIUM
        else -> WidthClass.EXPANDED
    }
    return HeimdallPosture(widthClass, widthDp, heightDp, fold)
}
