package io.jeiel85.dockmode.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class CalendarRefreshPolicyTest {

    private val seoul = TimeZone.getTimeZone("Asia/Seoul")
    private val minute = 60L * 1000L

    private fun at(zone: TimeZone, dayOfMonth: Int, hour: Int, minuteOfHour: Int = 0): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(2026, Calendar.DECEMBER, dayOfMonth, hour, minuteOfHour, 0)
        }.timeInMillis

    @Test
    fun `reloads when nothing was loaded yet`() {
        assertTrue(CalendarRefreshPolicy.shouldReload(at(seoul, 3, 12), null, null, seoul))
    }

    @Test
    fun `does not reload a fresh load on the same day`() {
        val loadedAt = at(seoul, 3, 12)
        val dayStart = CalendarFilters.localDayStart(loadedAt, seoul)
        assertFalse(CalendarRefreshPolicy.shouldReload(loadedAt + 5 * minute, loadedAt, dayStart, seoul))
    }

    @Test
    fun `reloads right after local midnight`() {
        val loadedAt = at(seoul, 3, 23, 55)
        val dayStart = CalendarFilters.localDayStart(loadedAt, seoul)
        assertTrue(CalendarRefreshPolicy.shouldReload(at(seoul, 4, 0, 0), loadedAt, dayStart, seoul))
    }

    @Test
    fun `reloads when the time zone moves the local date`() {
        val loadedAt = at(seoul, 3, 8)
        val dayStart = CalendarFilters.localDayStart(loadedAt, seoul)
        // Same instant, but in New York it is still 2 December.
        val newYork = TimeZone.getTimeZone("America/New_York")
        assertTrue(CalendarRefreshPolicy.shouldReload(loadedAt + minute, loadedAt, dayStart, newYork))
    }

    @Test
    fun `reloads once the data is older than the max age`() {
        val loadedAt = at(seoul, 3, 12)
        val dayStart = CalendarFilters.localDayStart(loadedAt, seoul)
        val maxAge = CalendarRefreshPolicy.DEFAULT_MAX_AGE_MILLIS
        assertFalse(CalendarRefreshPolicy.shouldReload(loadedAt + maxAge - 1, loadedAt, dayStart, seoul))
        assertTrue(CalendarRefreshPolicy.shouldReload(loadedAt + maxAge, loadedAt, dayStart, seoul))
    }

    @Test
    fun `reloads when the clock moved backwards`() {
        val loadedAt = at(seoul, 3, 12)
        val dayStart = CalendarFilters.localDayStart(loadedAt, seoul)
        assertTrue(CalendarRefreshPolicy.shouldReload(loadedAt - minute, loadedAt, dayStart, seoul))
    }
}
