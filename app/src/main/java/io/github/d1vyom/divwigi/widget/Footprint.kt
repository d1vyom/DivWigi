package io.github.d1vyom.divwigi.widget

enum class Size { VALUE, COMPACT, WIDE }

fun footprint(widthDp: Int, heightDp: Int): Size = when {
    widthDp < 130 || heightDp < 130 -> Size.VALUE
    widthDp < 250 -> Size.COMPACT
    else -> Size.WIDE
}
