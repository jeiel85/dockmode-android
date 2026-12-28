package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Test

class KeepWordsTest {
    @Test
    fun `joins the syllables of a word and leaves spaces alone`() {
        assertEquals("오\u2060늘 일\u2060정\u2060.", "오늘 일정.".keepWords())
    }

    @Test
    fun `leaves other languages unchanged`() {
        assertEquals("Today's events.\nTwo lines", "Today's events.\nTwo lines".keepWords())
    }
}
