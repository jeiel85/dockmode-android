package io.jeiel85.dockmode.util

/** Time written in words. Korean lights up letters on a fixed board; other languages use lines of words. */
object WordClock {
    // Reading left to right and top to bottom, every time of the day can be spelled on this board.
    // The last cell is not a letter: the screen draws the running second there.
    val KOREAN_BOARD = listOf("오전후열한두세", "네다섯여섯일곱", "여덟아홉시이삼", "사오십일이삼사", "오육칠팔구분ㆍ")

    private const val COLUMNS = 7

    /** Board positions (row * 7 + column) that spell the given time, in reading order. */
    fun koreanCells(hour24: Int, minute: Int): List<Int> {
        val cells = mutableListOf(at(0, 0), if (hour24 < 12) at(0, 1) else at(0, 2))
        cells += KOREAN_HOURS.getValue((hour24 + 11) % 12 + 1)
        cells += at(2, 4)
        if (minute == 0) return cells
        val tens = minute / 10
        when (tens) {
            2 -> cells += at(2, 5)
            3 -> cells += at(2, 6)
            4 -> cells += at(3, 0)
            5 -> cells += at(3, 1)
        }
        if (tens > 0) cells += at(3, 2)
        val ones = minute % 10
        if (ones in 1..4) cells += at(3, 2 + ones)
        if (ones >= 5) cells += at(4, ones - 5)
        cells += at(4, 5)
        return cells
    }

    fun koreanText(cells: List<Int>): String =
        cells.joinToString("") { KOREAN_BOARD[it / COLUMNS][it % COLUMNS].toString() }

    fun english(hour24: Int, minute: Int): List<String> {
        val hour = ENGLISH_NUMBERS[(hour24 + 11) % 12 + 1]
        return when {
            minute == 0 -> listOf(hour, "o’clock")
            minute < 10 -> listOf(hour, "oh", ENGLISH_NUMBERS[minute])
            minute < 20 -> listOf(hour, ENGLISH_NUMBERS[minute])
            minute % 10 == 0 -> listOf(hour, ENGLISH_TENS[minute / 10])
            else -> listOf(hour, ENGLISH_TENS[minute / 10], ENGLISH_NUMBERS[minute % 10])
        }
    }

    private fun at(row: Int, column: Int) = row * COLUMNS + column

    private val KOREAN_HOURS = mapOf(
        1 to listOf(at(0, 4)),
        2 to listOf(at(0, 5)),
        3 to listOf(at(0, 6)),
        4 to listOf(at(1, 0)),
        5 to listOf(at(1, 1), at(1, 2)),
        6 to listOf(at(1, 3), at(1, 4)),
        7 to listOf(at(1, 5), at(1, 6)),
        8 to listOf(at(2, 0), at(2, 1)),
        9 to listOf(at(2, 2), at(2, 3)),
        10 to listOf(at(0, 3)),
        11 to listOf(at(0, 3), at(0, 4)),
        12 to listOf(at(0, 3), at(0, 5)),
    )

    private const val TO_TEN = "zero one two three four five six seven eight nine ten"
    private const val TEENS = "eleven twelve thirteen fourteen fifteen sixteen seventeen eighteen nineteen"
    private val ENGLISH_NUMBERS = "$TO_TEN $TEENS".split(" ")
    private val ENGLISH_TENS = listOf("", "ten", "twenty", "thirty", "forty", "fifty")
}
