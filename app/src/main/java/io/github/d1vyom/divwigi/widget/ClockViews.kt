package io.github.d1vyom.divwigi.widget

import android.content.Context
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.store.Style

fun clockViews(
    context: Context,
    style: Style,
    size: Size,
    widthDp: Int = size.defaultWidthDp,
    heightDp: Int = size.defaultHeightDp,
): RemoteViews {
    val layout = when (style.preset) {
        "c2" -> R.layout.clock_c2
        "c3" -> R.layout.clock_c3
        "c4" -> R.layout.clock_c4
        "c5" -> R.layout.clock_c5
        else -> R.layout.clock_c1
    }
    val views = RemoteViews(context.packageName, layout)
    applyGlass(context, views, style, size, widthDp, heightDp)
    val accent = glassAccent(style.tint)
    val fontScale = context.resources.configuration.fontScale
    val valueOnly = size == Size.VALUE
    val hideDetail = valueOnly || (size == Size.COMPACT && fontScale > 1.3f)
    val timeSize = when (layout) {
        R.layout.clock_c2 -> if (valueOnly) 26 else 44
        R.layout.clock_c3 -> if (valueOnly) 32 else 41
        R.layout.clock_c4 -> when {
            valueOnly -> 32
            size == Size.COMPACT -> 28
            else -> 46
        }
        R.layout.clock_c5 -> if (valueOnly) 34 else 48
        else -> if (valueOnly) 34 else 44
    }
    val cappedScale = fontScale.coerceAtMost(if (size == Size.WIDE) 1.25f else 1.05f)
    val stacked = layout == R.layout.clock_c2
    val sideLabel = layout == R.layout.clock_c4 && !hideDetail
    val verticalLabel = layout in listOf(R.layout.clock_c3, R.layout.clock_c5) && !hideDetail
    val detailSize = 13f * cappedScale
    val timeWidth = widthDp - 12f - if (sideLabel) detailSize * 4 + 7 else 0f
    val timeHeight = heightDp - 8f - if (verticalLabel) detailSize * 1.3f else 0f
    val widthLimit = timeWidth / if (stacked) 1.6f else 3.3f
    val heightLimit = timeHeight / if (stacked) 2.6f else 1.3f
    val fittedTimeSize = minOf(timeSize * cappedScale, widthLimit, heightLimit).coerceAtLeast(1f)
    views.setTextViewTextSize(R.id.clock_time, TypedValue.COMPLEX_UNIT_DIP, fittedTimeSize)
    if (stacked) {
        views.setTextColor(R.id.clock_minutes, accent)
        views.setTextViewTextSize(R.id.clock_minutes, TypedValue.COMPLEX_UNIT_DIP, fittedTimeSize)
    }
    if (layout in listOf(R.layout.clock_c3, R.layout.clock_c4, R.layout.clock_c5)) {
        views.setTextColor(R.id.clock_detail, accent)
        views.setTextViewTextSize(R.id.clock_detail, TypedValue.COMPLEX_UNIT_DIP, detailSize)
        views.setViewVisibility(R.id.clock_detail, if (hideDetail) View.GONE else View.VISIBLE)
    }
    return views
}
