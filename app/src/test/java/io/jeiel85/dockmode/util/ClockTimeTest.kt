package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ClockTimeTest {
    @Test
    fun `digits follow the 12 or 24 hour setting`() {
        assertEquals("09:05", ClockTime(9, 5, 0).digits(is24Hour = true))
        assertEquals("9:05", ClockTime(9, 5, 0).digits(is24Hour = false))
        assertEquals("00:00", ClockTime(0, 0, 0).digits(is24Hour = true))
        assertEquals("12:00", ClockTime(0, 0, 0).digits(is24Hour = false))
        assertEquals("11:59", ClockTime(23, 59, 0).digits(is24Hour = false))
    }
}
