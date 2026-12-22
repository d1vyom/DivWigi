package io.github.d1vyom.divwigi.catalog

import io.github.d1vyom.divwigi.catalog.Family.BATTERY
import io.github.d1vyom.divwigi.catalog.Family.CALENDAR
import io.github.d1vyom.divwigi.catalog.Family.CLOCK
import org.junit.Assert.assertEquals
import org.junit.Test

class CatalogTest {
    @Test fun clockPresetsFollowSpecificationOrder() {
        assertEquals((1..5).map { "c$it" }, catalog(CLOCK).map { it.id })
    }

    @Test fun allPresetsHaveDistinctStableIds() {
        assertEquals(15, catalog(null).distinctBy { it.id }.size)
    }

    @Test fun calendarPresetsFollowSpecificationOrder() {
        assertEquals((1..5).map { "d$it" }, catalog(CALENDAR).map { it.id })
    }

    @Test fun batteryPresetsFollowSpecificationOrder() {
        assertEquals((1..5).map { "b$it" }, catalog(BATTERY).map { it.id })
    }

    @Test fun allPresetsHavePreferredCellFootprints() {
        assertEquals(
            listOf(2, 2, 2, 4, 4, 2, 4, 4, 4, 2, 2, 4, 4, 2, 2),
            catalog(null).map { it.columns },
        )
        assertEquals(List(15) { 2 }, catalog(null).map { it.rows })
    }
}
