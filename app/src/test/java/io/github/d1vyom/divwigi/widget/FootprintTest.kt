package io.github.d1vyom.divwigi.widget

import org.junit.Assert.assertEquals
import org.junit.Test

class FootprintTest {
    @Test fun narrowFootprintShowsOnlyValue() {
        assertEquals(Size.VALUE, footprint(129, 300))
    }

    @Test fun belowWideThresholdUsesCompact() {
        assertEquals(Size.COMPACT, footprint(249, 130))
    }

    @Test fun atWideThresholdUsesWide() {
        assertEquals(Size.WIDE, footprint(250, 130))
    }

    @Test fun shortFootprintShowsOnlyValue() {
        assertEquals(Size.VALUE, footprint(249, 129))
    }
}
