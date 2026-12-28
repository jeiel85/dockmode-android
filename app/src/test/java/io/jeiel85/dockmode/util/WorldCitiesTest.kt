package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.R
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class WorldCitiesTest {
    private val now = Instant.parse("2026-12-28T01:28:00Z").toEpochMilli()

    @Test
    fun `seoul sees new york yesterday and skips tokyo`() {
        val cities = WorldCities.at(now, TimeZone.getTimeZone("Asia/Seoul"))
        val expected = listOf(R.string.city_new_york, R.string.city_london, R.string.city_sydney)
        assertEquals(expected, cities.map { it.nameRes })
        assertEquals(ClockTime(20, 28, 0), cities[0].time)
        assertEquals(-1, cities[0].dayOffset)
        assertEquals(-14 * 60, cities[0].offsetMinutes)
        assertEquals(0, cities[1].dayOffset)
        assertEquals(120, cities[2].offsetMinutes)
    }
}
