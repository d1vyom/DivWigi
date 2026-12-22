package io.github.d1vyom.divwigi.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class GridTest {
    @Test fun leavesSpaceForBothPreviewsAndLargeLabels() {
        assertEquals(2, gridColumns(360, 1f))
        assertEquals(1, gridColumns(320, 1f))
        assertEquals(1, gridColumns(600, 2f))
    }
}
