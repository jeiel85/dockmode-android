package io.jeiel85.dockmode.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    fun formatTime(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        is24Hour: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val pattern = when {
            is24Hour -> "HH:mm"
            locale.language == "ko" -> "a h:mm"
            else -> "h:mm a"
        }
        return SimpleDateFormat(pattern, locale).apply { this.timeZone = timeZone }.format(Date(millis))
    }

    fun formatDate(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val pattern = when (locale.language) {
            "ko" -> "M월 d일 EEEE"
            "ja" -> "M月d日 EEEE"
            "zh" -> "M月d日 EEEE"
            else -> "EEE, MMM d"
        }
        return SimpleDateFormat(pattern, locale).apply { this.timeZone = timeZone }.format(Date(millis))
    }

    fun formatWeekday(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String = SimpleDateFormat("EEEE", locale).apply { this.timeZone = timeZone }.format(Date(millis))

    fun formatMonthDay(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val pattern = if (locale.language == "ko") "M월 d일" else "MMM d"
        return SimpleDateFormat(pattern, locale).apply { this.timeZone = timeZone }.format(Date(millis))
    }

    /** AM/PM in the given language. */
    fun formatPeriod(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String = SimpleDateFormat("a", locale).apply { this.timeZone = timeZone }.format(Date(millis))

    fun formatMonth(
        millis: Long,
        locale: Locale = Locale.getDefault(),
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        val pattern = if (locale.language == "ko") "M월" else "MMMM"
        return SimpleDateFormat(pattern, locale).apply { this.timeZone = timeZone }.format(Date(millis))
    }

    fun formatEventTimeRange(
        startMillis: Long,
        endMillis: Long,
        allDay: Boolean,
        locale: Locale = Locale.getDefault(),
        is24Hour: Boolean = true,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): String {
        if (allDay) {
            return ""
        }
        val start = formatTime(startMillis, locale, is24Hour, timeZone)
        if (endMillis <= startMillis) return start
        val end = formatTime(endMillis, locale, is24Hour, timeZone)
        return "$start – $end"
    }
}
