package io.github.d1vyom.divwigi.catalog

import androidx.annotation.StringRes
import io.github.d1vyom.divwigi.R
import io.github.d1vyom.divwigi.catalog.Family.BATTERY
import io.github.d1vyom.divwigi.catalog.Family.CALENDAR
import io.github.d1vyom.divwigi.catalog.Family.CLOCK

enum class Family { CLOCK, CALENDAR, BATTERY }

data class Preset(
    val id: String,
    val family: Family,
    @StringRes val nameRes: Int,
    val columns: Int,
    val rows: Int,
)

private val presets = listOf(
    Preset("c1", CLOCK, R.string.preset_centered_time, 2, 2),
    Preset("c2", CLOCK, R.string.preset_stacked_time, 2, 2),
    Preset("c3", CLOCK, R.string.preset_time_over_date, 2, 2),
    Preset("c4", CLOCK, R.string.preset_time_beside_weekday, 4, 2),
    Preset("c5", CLOCK, R.string.preset_date_over_time, 4, 2),
    Preset("d1", CALENDAR, R.string.preset_day_tile, 2, 2),
    Preset("d2", CALENDAR, R.string.preset_week_strip, 4, 2),
    Preset("d3", CALENDAR, R.string.preset_month_grid, 4, 2),
    Preset("d4", CALENDAR, R.string.preset_weekday_and_date, 4, 2),
    Preset("d5", CALENDAR, R.string.preset_month_progress, 2, 2),
    Preset("b1", BATTERY, R.string.preset_battery_ring, 2, 2),
    Preset("b2", BATTERY, R.string.preset_battery_bar, 4, 2),
    Preset("b3", BATTERY, R.string.preset_battery_segments, 4, 2),
    Preset("b4", BATTERY, R.string.preset_battery_cell, 2, 2),
    Preset("b5", BATTERY, R.string.preset_charging_status, 2, 2),
)

fun catalog(family: Family?): List<Preset> =
    if (family == null) presets.toList() else presets.filter { it.family == family }
