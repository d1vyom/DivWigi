package io.github.d1vyom.divwigi.widget

import android.content.Context
import android.text.format.DateFormat
import android.view.View
import android.view.View.MeasureSpec
import android.widget.TextClock
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.store.Style
import io.github.d1vyom.divwigi.store.Tint
import org.junit.Assert.assertEquals
import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ClockTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test fun liveTimeAndResponsiveDetails() = onMainThread {
        for (preset in 1..5) {
            for (size in Size.entries) {
                val views = clockViews(context, Style("c$preset", Tint.MINT, 70, 24), size)
                val root = views.apply(context, null)
                val time = root.findViewById<TextClock>(R.id.clock_time)
                assertEquals(View.VISIBLE, time.visibility)
                assertNotNull(time.format12Hour)
                assertNotNull(time.format24Hour)
                val detail = root.findViewById<View>(R.id.clock_detail)
                if (preset in 3..5) {
                    val hideDetail = size == Size.VALUE ||
                        (size == Size.COMPACT && context.resources.configuration.fontScale > 1.3f)
                    assertEquals(
                        if (hideDetail) View.GONE else View.VISIBLE,
                        detail.visibility,
                    )
                }
            }
        }
    }

    @Test fun labelOrderTracksEachPreset() = onMainThread {
        for (preset in 3..5) {
            val root = clockViews(context, Style("c$preset", Tint.FROST, 70, 24), Size.WIDE)
                .apply(context, null)
            val density = context.resources.displayMetrics.density
            val width = (260 * density).toInt()
            val height = (140 * density).toInt()
            root.measure(
                MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
            )
            root.layout(0, 0, width, height)
            val time = root.findViewById<View>(R.id.clock_time)
            val detail = root.findViewById<View>(R.id.clock_detail)
            when (preset) {
                3 -> assertTrue(detail.top >= time.bottom)
                4 -> assertTrue(detail.left >= time.right || detail.right <= time.left)
                5 -> assertTrue(detail.bottom <= time.top)
            }
        }
    }

    @Test fun platformClockFormatsMidnightAndUsesTimeZone() = onMainThread {
        val root = clockViews(context, Style("c1", Tint.FROST, 70, 24), Size.COMPACT)
            .apply(context, null)
        val clock = root.findViewById<TextClock>(R.id.clock_time)
        val midnight = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.JANUARY, 1)
        }
        assertEquals(
            DateFormat.format("h:mm", midnight).toString(),
            DateFormat.format(clock.format12Hour, midnight).toString(),
        )
        assertEquals(
            DateFormat.format("HH:mm", midnight).toString(),
            DateFormat.format(clock.format24Hour, midnight).toString(),
        )
        clock.onVisibilityAggregated(true)
        try {
            for (zone in listOf("UTC", "Asia/Kolkata")) {
                val before = Calendar.getInstance(TimeZone.getTimeZone(zone))
                clock.timeZone = zone
                val after = Calendar.getInstance(TimeZone.getTimeZone(zone))
                val format = if (DateFormat.is24HourFormat(context)) clock.format24Hour else clock.format12Hour
                val expected = listOf(before, after).map { DateFormat.format(format, it).toString() }
                val actual = clock.text.toString()
                assertTrue("Time in $zone was '$actual', expected one of $expected", actual in expected)
            }
        } finally {
            clock.onVisibilityAggregated(false)
        }
    }
    @Test fun narrowAndShortFacesFitAtLargeFontScale() = onMainThread {
        val config = android.content.res.Configuration(context.resources.configuration)
        config.fontScale = 2f
        val largeText = context.createConfigurationContext(config)
        val density = largeText.resources.displayMetrics.density
        for ((widthDp, heightDp) in listOf(72 to 130, 130 to 56, 130 to 130)) {
            for (preset in 1..5) {
                val views = clockViews(
                    largeText, Style("c$preset", Tint.FROST, 70, 24),
                    footprint(widthDp, heightDp), widthDp, heightDp,
                )
                val root = views.apply(largeText, null)
                val width = (widthDp * density).toInt()
                val height = (heightDp * density).toInt()
                val time = root.findViewById<TextClock>(R.id.clock_time)
                time.text = if (preset == 2) "23" else "23:59"
                val values = if (preset == 2) {
                    val minutes = root.findViewById<TextClock>(R.id.clock_minutes)
                    minutes.text = "59"
                    listOf(time, minutes)
                } else {
                    listOf(time)
                }
                root.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
                )
                root.layout(0, 0, width, height)
                for (value in values) {
                    assertTrue(value.text.isNotEmpty())
                    assertTrue(value.paint.measureText(value.text.toString()) <= value.width)
                    val metrics = value.paint.fontMetrics
                    assertTrue(metrics.descent - metrics.ascent <= value.height + 1)
                    assertTrue(value.bottom <= value.parent.let { (it as View).height })
                }
            }
        }
    }
    private fun onMainThread(block: () -> Unit) {
        var result: Result<Unit>? = null
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            result = runCatching(block)
        }
        checkNotNull(result).getOrThrow()
    }
}
