package io.jeiel85.dockmode.standby.draw

import androidx.compose.runtime.Immutable

/**
 * Current time for everything on the standby screen. Reading [millis] recomposes every second, so
 * composables that only show minutes use [rememberMinute].
 */
@Immutable
class StandbyClock(val millis: () -> Long, val is24Hour: Boolean)
