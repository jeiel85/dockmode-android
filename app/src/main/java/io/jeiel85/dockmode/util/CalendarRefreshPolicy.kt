package io.jeiel85.dockmode.util

import java.util.TimeZone

/**
 * Decides when the standby screen must re-query CalendarProvider. The screen can stay up for a
 * whole night, so a single load at start-up would keep showing yesterday's agenda after midnight
 * (or after a time zone change) and would never pick up events added while docked.
 */
object CalendarRefreshPolicy {
    const val DEFAULT_MAX_AGE_MILLIS: Long = 15L * 60L * 1000L

    fun shouldReload(
        nowMillis: Long,
        lastLoadMillis: Long?,
        lastLoadDayStart: Long?,
        timeZone: TimeZone = TimeZone.getDefault(),
        maxAgeMillis: Long = DEFAULT_MAX_AGE_MILLIS,
    ): Boolean {
        if (lastLoadMillis == null || lastLoadDayStart == null) return true
        if (CalendarFilters.localDayStart(nowMillis, timeZone) != lastLoadDayStart) return true
        // A clock set backwards also counts as stale.
        return nowMillis < lastLoadMillis || nowMillis - lastLoadMillis >= maxAgeMillis
    }
}
