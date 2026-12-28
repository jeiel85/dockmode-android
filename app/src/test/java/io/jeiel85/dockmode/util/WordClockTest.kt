package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordClockTest {
    private fun ko(hour: Int, minute: Int) = WordClock.koreanText(WordClock.koreanCells(hour, minute))

    @Test
    fun `korean board spells the time`() {
        assertEquals("오전열시이십팔분", ko(10, 28))
        assertEquals("오후열두시", ko(12, 0))
        assertEquals("오전열두시오분", ko(0, 5))
        assertEquals("오후열한시오십구분", ko(23, 59))
        assertEquals("오후다섯시십분", ko(17, 10))
        assertEquals("오전아홉시사십사분", ko(9, 44))
        assertEquals("오후세시삼십삼분", ko(15, 33))
    }

    @Test
    fun `every minute reads in board order`() {
        for (hour in 0..23) {
            for (minute in 0..59) {
                val cells = WordClock.koreanCells(hour, minute)
                assertEquals("$hour:$minute", cells.sorted().distinct(), cells)
                assertTrue(cells.all { it in 0 until 34 })
            }
        }
    }

    @Test
    fun `english words`() {
        assertEquals(listOf("ten", "twenty", "eight"), WordClock.english(10, 28))
        assertEquals(listOf("twelve", "o’clock"), WordClock.english(0, 0))
        assertEquals(listOf("one", "oh", "five"), WordClock.english(13, 5))
        assertEquals(listOf("nine", "forty"), WordClock.english(21, 40))
    }
}
