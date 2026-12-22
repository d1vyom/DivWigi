package io.github.d1vyom.divwigi.ui

import android.widget.FrameLayout
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import io.github.d1vyom.divwigi.catalog.Preset
import io.github.d1vyom.divwigi.store.Style
import io.github.d1vyom.divwigi.widget.clockViews
import io.github.d1vyom.divwigi.widget.footprint

@Composable
internal fun Preview(preset: Preset, style: Style, expanded: Boolean = false) {
    val wide = preset.columns == 4
    val height = if (expanded) 216.dp else 156.dp
    BoxWithConstraints(
        Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(16.dp))
            .clearAndSetSemantics { }
            .drawBehind {
                val mist = when (preset.id.last()) {
                    '1', '4' -> Color(0xFF8296C5)
                    '2', '5' -> Color(0xFF77ADA9)
                    else -> Color(0xFFA18AAE)
                }
                drawRect(Brush.linearGradient(listOf(mist, Color(0xFF313950), mist.copy(alpha = .7f))))
            },
        contentAlignment = Alignment.Center,
    ) {
        val inset = if (maxWidth >= 154.dp) 12.dp else 0.dp
        val width = minOf(maxWidth - inset * 2, if (wide) 392.dp else height - 20.dp)
        val viewHeight = if (wide) height - 20.dp else width
        val w = width.value.toInt()
        val h = viewHeight.value.toInt()
        key(style, w, h) {
            AndroidView(
                modifier = Modifier.size(width, viewHeight),
                factory = { context ->
                    FrameLayout(context).apply {
                        val views = clockViews(context, style, footprint(w, h), w, h)
                        addView(views.apply(context, this))
                    }
                },
            )
        }
    }
}
