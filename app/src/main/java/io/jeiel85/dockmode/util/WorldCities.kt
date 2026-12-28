package io.jeiel85.dockmode.util

import androidx.annotation.StringRes
import io.jeiel85.dockmode.R
import java.util.TimeZone

/** Current time in three well-known cities that are not in the user's own time zone. */
object WorldCities {
    data class CityTime(
        @StringRes val nameRes: Int,
        val time: ClockTime,
        /** -1, 0 or 1 day from the local date. */
        val dayOffset: Int,
        val offsetMinutes: Int,
    )

    private val CITIES = listOf(
        R.string.city_new_york to "America/New_York",
        R.string.city_london to "Europe/London",
        R.string.city_tokyo to "Asia/Tokyo",
        R.string.city_sydney to "Australia/Sydney",
        R.string.city_los_angeles to "America/Los_Angeles",
        R.string.city_paris to "Europe/Paris",
    )
    private const val SHOWN = 3

    fun at(nowMillis: Long, local: TimeZone = TimeZone.getDefault()): List<CityTime> = CITIES
        .map { (name, id) -> name to TimeZone.getTimeZone(id) }
        .filter { (_, zone) -> zone.getOffset(nowMillis) != local.getOffset(nowMillis) }
        .take(SHOWN)
        .map { (name, zone) ->
            CityTime(
                nameRes = name,
                time = ClockTime.of(nowMillis, zone),
                dayOffset = (localDay(nowMillis, zone) - localDay(nowMillis, local)).toInt(),
                offsetMinutes = (zone.getOffset(nowMillis) - local.getOffset(nowMillis)) / 60_000,
            )
        }

    private fun localDay(millis: Long, zone: TimeZone): Long =
        Math.floorDiv(millis + zone.getOffset(millis), DAY_MILLIS)

    private const val DAY_MILLIS = 86_400_000L
}
