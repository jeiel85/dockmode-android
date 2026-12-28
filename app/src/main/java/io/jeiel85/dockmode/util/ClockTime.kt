package io.jeiel85.dockmode.util

import java.util.Calendar
import java.util.TimeZone

/** Wall clock fields of one instant. */
data class ClockTime(val hour: Int, val minute: Int, val second: Int) {
    /** Minutes since midnight. */
    val minuteOfDay: Int get() = hour * 60 + minute

    /** "10:28" style digits. The 12-hour form has no leading zero. */
    fun digits(is24Hour: Boolean): String {
        val shownHour = if (is24Hour) hour.toString().padStart(2, '0') else ((hour + 11) % 12 + 1).toString()
        return shownHour + ":" + minute.toString().padStart(2, '0')
    }

    companion object {
        fun of(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): ClockTime {
            val calendar = Calendar.getInstance(timeZone)
            calendar.timeInMillis = millis
            return ClockTime(
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                calendar.get(Calendar.SECOND),
            )
        }
    }
}
