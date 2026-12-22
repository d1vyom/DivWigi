package io.github.d1vyom.divwigi.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.widget.RemoteViews
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.store.Style
import io.github.d1vyom.divwigi.store.Tint
import kotlin.math.roundToInt

internal fun glassAccent(tint: Tint): Int = when (tint) {
    Tint.FROST -> Color.rgb(221, 231, 242)
    Tint.SKY -> Color.rgb(185, 224, 255)
    Tint.MINT -> Color.rgb(178, 244, 218)
}

internal val Size.defaultWidthDp: Int get() = if (this == Size.WIDE) 260 else 140
internal val Size.defaultHeightDp: Int get() = if (this == Size.VALUE) 90 else 140

fun applyGlass(
    context: Context,
    views: RemoteViews,
    style: Style,
    size: Size,
    widthDp: Int = size.defaultWidthDp,
    heightDp: Int = size.defaultHeightDp,
) {
    val safeWidth = widthDp.coerceAtLeast(1)
    val safeHeight = heightDp.coerceAtLeast(1)
    // Keep bitmap transport bounded while preserving the host aspect ratio.
    val scale = minOf(1f, 640f / maxOf(safeWidth, safeHeight))
    val width = (safeWidth * scale).roundToInt().coerceAtLeast(1)
    val height = (safeHeight * scale).roundToInt().coerceAtLeast(1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val bounds = RectF(0.5f, 0.5f, width - 0.5f, height - 0.5f)
    val radius = style.radius.coerceIn(16, 32) * scale
    val alpha = (style.opacity.coerceIn(40, 90) * 2.55f).roundToInt()
    val accent = glassAccent(style.tint)
    val top = Color.argb(alpha, Color.red(accent) / 7, Color.green(accent) / 6, Color.blue(accent) / 5)
    val bottom = Color.argb(alpha, 10, 14, 22)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), top, bottom, Shader.TileMode.CLAMP)
    canvas.drawRoundRect(bounds, radius, radius, paint)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 1f
    val edge = accent and 0x00ffffff or 0x58000000
    paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), edge, 0x20ffffff, Shader.TileMode.CLAMP)
    canvas.drawRoundRect(bounds, radius, radius, paint)
    bitmap.density = context.resources.displayMetrics.densityDpi
    views.setImageViewBitmap(R.id.widget_glass, bitmap)
}
