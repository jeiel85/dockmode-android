package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class CalendarDayMatchTest {

    private val seoul = TimeZone.getTimeZone("Asia/Seoul")
    private val newYork = TimeZone.getTimeZone("America/New_York")
    private val utc = TimeZone.getTimeZone("UTC")
    private val day = 24L * 60L * 60L * 1000L

    private fun at(zone: TimeZone, year: Int, month: Int, dayOfMonth: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(year, month, dayOfMonth, hour, minute, 0)
        }.timeInMillis

    private fun timed(start: Long, end: Long) =
        CalendarEventSummary(id = 1, title = "t", startsAtMillis = start, endsAtMillis = end, allDay = false)

    private fun allDay(year: Int, month: Int, dayOfMonth: Int, days: Int = 1): CalendarEventSummary {
        val start = at(utc, year, month, dayOfMonth, 0)
        return CalendarEventSummary(
            id = 2,
            title = "a",
            startsAtMillis = start,
            endsAtMillis = start + days * day,
            allDay = true,
        )
    }

    @Test
    fun `all-day event matches its own date in a negative UTC offset zone`() {
        // 2026-12-03 20:00 in New York is already 2026-12-04 in UTC.
        val now = at(newYork, 2026, Calendar.DECEMBER, 3, 20)
        assertTrue(CalendarFilters.occursOnLocalDay(allDay(2026, Calendar.DECEMBER, 3), now, newYork))
        assertFalse(CalendarFilters.occursOnLocalDay(allDay(2026, Calendar.DECEMBER, 4), now, newYork))
    }

    @Test
    fun `all-day event matches its own date in a positive UTC offset zone`() {
        // 2026-12-03 07:00 in Seoul is still 2026-12-02 in UTC.
        val now = at(seoul, 2026, Calendar.DECEMBER, 3, 7)
        assertTrue(CalendarFilters.occursOnLocalDay(allDay(2026, Calendar.DECEMBER, 3), now, seoul))
        assertFalse(CalendarFilters.occursOnLocalDay(allDay(2026, Calendar.DECEMBER, 2), now, seoul))
    }

    @Test
    fun `old all-day event is not treated as today`() {
        val now = at(seoul, 2026, Calendar.DECEMBER, 3, 12)
        assertFalse(CalendarFilters.occursOnLocalDay(allDay(2024, Calendar.MAY, 1), now, seoul))
    }

    @Test
    fun `multi-day all-day event matches every covered date`() {
        val event = allDay(2026, Calendar.DECEMBER, 2, days = 3)
        assertTrue(CalendarFilters.occursOnLocalDay(event, at(seoul, 2026, Calendar.DECEMBER, 4, 23), seoul))
        assertFalse(CalendarFilters.occursOnLocalDay(event, at(seoul, 2026, Calendar.DECEMBER, 5, 0), seoul))
    }

    @Test
    fun `timed event uses local midnight bounds`() {
        val now = at(seoul, 2026, Calendar.DECEMBER, 3, 12)
        val lateYesterday = timed(at(seoul, 2026, Calendar.DECEMBER, 2, 22), at(seoul, 2026, Calendar.DECEMBER, 3, 0))
        val overnight = timed(at(seoul, 2026, Calendar.DECEMBER, 2, 23), at(seoul, 2026, Calendar.DECEMBER, 3, 1))
        val tomorrow = timed(at(seoul, 2026, Calendar.DECEMBER, 4, 0), at(seoul, 2026, Calendar.DECEMBER, 4, 1))
        val lastMinuteStart = at(seoul, 2026, Calendar.DECEMBER, 3, 23, 59)
        val lastMinute = timed(lastMinuteStart, lastMinuteStart)

        assertFalse(CalendarFilters.occursOnLocalDay(lateYesterday, now, seoul))
        assertTrue(CalendarFilters.occursOnLocalDay(overnight, now, seoul))
        assertFalse(CalendarFilters.occursOnLocalDay(tomorrow, now, seoul))
        assertTrue(CalendarFilters.occursOnLocalDay(lastMinute, now, seoul))
    }

    @Test
    fun `timed event on a DST transition day uses the 25-hour local day`() {
        // 2026-11-01 is the end of DST in New York: the local day lasts 25 hours.
        val now = at(newYork, 2026, Calendar.NOVEMBER, 1, 12)
        val lateEvening = timed(
            at(newYork, 2026, Calendar.NOVEMBER, 1, 23, 30),
            at(newYork, 2026, Calendar.NOVEMBER, 1, 23, 45),
        )
        assertTrue(CalendarFilters.occursOnLocalDay(lateEvening, now, newYork))
        val dayStart = CalendarFilters.localDayStart(now, newYork)
        assertEquals(at(newYork, 2026, Calendar.NOVEMBER, 1, 0), dayStart)
    }
}
