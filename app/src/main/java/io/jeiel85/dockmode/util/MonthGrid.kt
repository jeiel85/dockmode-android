package io.jeiel85.dockmode.util

import java.util.Calendar
import java.util.TimeZone

/** Cells of one calendar month; null is an empty cell before the 1st or after the last day. */
data class MonthGrid(
    val firstDayOfWeek: Int,
    val today: Int,
    val weeks: List<List<Int?>>,
) {
    /** Calendar.SUNDAY..SATURDAY for each column. */
    val weekdays: List<Int> get() = (0 until DAYS).map { (firstDayOfWeek - 1 + it) % DAYS + 1 }

    companion object {
        private const val DAYS = 7

        fun of(
            nowMillis: Long,
            firstDayOfWeek: Int,
            timeZone: TimeZone = TimeZone.getDefault(),
        ): MonthGrid {
            val calendar = Calendar.getInstance(timeZone)
            calendar.timeInMillis = nowMillis
            val today = calendar.get(Calendar.DAY_OF_MONTH)
            val length = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            val lead = (calendar.get(Calendar.DAY_OF_WEEK) - firstDayOfWeek + DAYS) % DAYS
            val cells = List<Int?>(lead) { null } + (1..length)
            val weeks = cells.chunked(DAYS).map { week -> week + List(DAYS - week.size) { null } }
            return MonthGrid(firstDayOfWeek, today, weeks)
        }
    }
}
