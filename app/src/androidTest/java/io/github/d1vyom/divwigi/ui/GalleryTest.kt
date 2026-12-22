package io.github.d1vyom.divwigi.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.junit4.StateRestorationTester
import io.github.d1vyom.divwigi.catalog.*
import io.github.d1vyom.divwigi.store.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GalleryTest {
    @get:Rule val rule = createComposeRule()

    private fun assertAllClocksReachable() {
        val names = listOf("Centered Time", "Stacked Time", "Time over Date",
            "Time beside Weekday", "Date over Time")
        val grid = rule.onNodeWithTag("grid")
        for ((index, name) in names.withIndex()) {
            grid.performScrollToKey("c${index + 1}")
            rule.onNode(hasTestTag("preset") and hasText(name)).assertIsDisplayed()
        }
        grid.performScrollToKey("c1")
    }

    @Test fun doubleFontScaleMakesCompactCardsFillGrid() {
        rule.setContent {
            val density = Density(LocalDensity.current.density, fontScale = 2f)
            CompositionLocalProvider(LocalDensity provides density) {
                DivWigiTheme { Gallery(catalog(Family.CLOCK)) {} }
            }
        }
        val grid = rule.onNodeWithTag("grid")
        val bounds = grid.getUnclippedBoundsInRoot()
        val gridWidth = bounds.right - bounds.left
        for ((key, name) in listOf("c1" to "Centered Time", "c2" to "Stacked Time")) {
            grid.performScrollToKey(key)
            rule.onNode(hasTestTag("preset") and hasText(name)).assertWidthIsEqualTo(gridWidth)
        }
    }

    @Test fun cancelDiscardsRestoredDraftAndKeepsFilter() {
        val restoration = StateRestorationTester(rule)
        restoration.setContent {
            DivWigiTheme { WidgetBrowser(catalog(Family.CLOCK)) { error("Unexpected save") } }
        }
        rule.onNodeWithText("Clock").performClick()
        assertAllClocksReachable()
        rule.onNodeWithText("Centered Time").performClick()
        rule.onNodeWithText("Mint").performScrollTo().performClick()
        restoration.emulateSavedInstanceStateRestore()
        rule.onNodeWithText("Mint").performScrollTo().assertIsSelected()
        rule.onNodeWithText("Cancel").performScrollTo().performClick()
        rule.onNodeWithText("Clock").assertIsSelected()
        assertAllClocksReachable()
        rule.onNodeWithText("Centered Time").performClick()
        rule.onNodeWithText("Frost").performScrollTo().assertIsSelected()
    }

    @Test fun cancelReturnsToScrolledPreset() {
        rule.setContent {
            DivWigiTheme { WidgetBrowser(catalog(Family.CLOCK)) { error("Unexpected save") } }
        }
        rule.onNodeWithTag("grid").performScrollToNode(hasText("Date over Time"))
        rule.onNodeWithText("Date over Time").performClick()
        rule.onNodeWithText("Cancel").performScrollTo().performClick()
        rule.onNodeWithTag("grid").assertIsDisplayed()
        rule.onNodeWithText("Date over Time").assertIsDisplayed()
    }

    @Test fun saveUsesSliderBoundsAndChosenRadius() {
        var saved: Style? = null
        rule.setContent { DivWigiTheme { Customize(defaultStyle(Family.CLOCK), { saved = it }, {}) } }
        for ((opacity, radius) in listOf(40 to 16, 90 to 32, 55 to 24)) {
            rule.onNodeWithTag("opacity").performScrollTo()
                .performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.SetProgress) {
                    it(opacity.toFloat())
                }
            rule.onNodeWithText("$radius dp").performScrollTo().performClick()
            rule.onNodeWithText("Save").performScrollTo().performClick()
            rule.runOnIdle { assertEquals(Style("c1", Tint.FROST, opacity, radius), saved) }
        }
    }
}
