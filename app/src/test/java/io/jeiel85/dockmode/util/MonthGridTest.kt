package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.util.Calendar
import java.util.TimeZone

class MonthGridTest {
    private val seoul = TimeZone.getTimeZone("Asia/Seoul")

    @Test
    fun `december 2026 starts on tuesday`() {
        val now = Instant.parse("2026-12-28T04:00:00Z").toEpochMilli()
        val sunday = MonthGrid.of(now, Calendar.SUNDAY, seoul)
        assertEquals(28, sunday.today)
        assertEquals(listOf(null, null, 1, 2, 3, 4, 5), sunday.weeks.first())
        assertEquals(listOf(27, 28, 29, 30, 31, null, null), sunday.weeks.last())

        val monday = MonthGrid.of(now, Calendar.MONDAY, seoul)
        assertEquals(listOf(null, 1, 2, 3, 4, 5, 6), monday.weeks.first())
        assertEquals(Calendar.SUNDAY, monday.weekdays.last())
    }

    @Test
    fun `day follows the time zone`() {
        val now = Instant.parse("2026-12-31T16:00:00Z").toEpochMilli()
        assertEquals(1, MonthGrid.of(now, Calendar.SUNDAY, seoul).today)
    }
}
