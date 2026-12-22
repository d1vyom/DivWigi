package io.github.d1vyom.divwigi.ui

// Two 148 dp cards, one 12 dp gutter and two 20 dp margins.
internal fun gridColumns(widthDp: Int, fontScale: Float) =
    if (widthDp >= 348 && fontScale < 1.5f) 2 else 1
