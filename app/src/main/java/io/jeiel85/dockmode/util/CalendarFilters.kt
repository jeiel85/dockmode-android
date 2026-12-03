package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import java.util.Calendar
import java.util.TimeZone

object CalendarFilters {
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L
    private val UTC: TimeZone = TimeZone.getTimeZone("UTC")

    fun todayEvents(
        events: List<CalendarEventSummary>,
        nowMillis: Long,
    ): List<CalendarEventSummary> {
        return events
            .filter { it.endsAtMillis >= nowMillis || it.allDay }
            .sortedBy { it.startsAtMillis }
    }

    fun nextEvent(
        events: List<CalendarEventSummary>,
        nowMillis: Long,
    ): CalendarEventSummary? {
        return events
            .filter { !it.allDay }
            .filter { it.startsAtMillis >= nowMillis }
            .minByOrNull { it.startsAtMillis }
    }

    /**
     * Local midnight that starts the day containing [nowMillis] in [timeZone].
     */
    fun localDayStart(
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        val calendar = Calendar.getInstance(timeZone)
        calendar.timeInMillis = nowMillis
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    /**
     * Whether [event] falls on the local calendar day that contains [nowMillis].
     *
     * Timed events are compared against local midnight bounds. All-day events are stored by
     * CalendarProvider as UTC midnight bounds, so they are compared against the UTC midnight of
     * the same calendar date instead of the local instant; otherwise an all-day event shows up a
     * day early or late in zones with a non-zero UTC offset.
     */
    fun occursOnLocalDay(
        event: CalendarEventSummary,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Boolean {
        val dayStart: Long
        val dayEnd: Long
        if (event.allDay) {
            dayStart = utcMidnightOfLocalDate(nowMillis, timeZone)
            dayEnd = dayStart + DAY_MILLIS
        } else {
            dayStart = localDayStart(nowMillis, timeZone)
            dayEnd = nextLocalDayStart(dayStart, timeZone)
        }
        val start = event.startsAtMillis
        val end = if (event.endsAtMillis > start) event.endsAtMillis else start + 1
        return start < dayEnd && end > dayStart
    }

    private fun nextLocalDayStart(dayStart: Long, timeZone: TimeZone): Long {
        val calendar = Calendar.getInstance(timeZone)
        calendar.timeInMillis = dayStart
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        return calendar.timeInMillis
    }

    private fun utcMidnightOfLocalDate(nowMillis: Long, timeZone: TimeZone): Long {
        val local = Calendar.getInstance(timeZone)
        local.timeInMillis = nowMillis
        val utc = Calendar.getInstance(UTC)
        utc.clear()
        utc.set(
            local.get(Calendar.YEAR),
            local.get(Calendar.MONTH),
            local.get(Calendar.DAY_OF_MONTH),
            0,
            0,
            0,
        )
        return utc.timeInMillis
    }
}
