package io.jeiel85.dockmode.domain.model

data class BatteryStatus(
    val chargingState: ChargingState = ChargingState.Unknown,
    // Remaining charge in percent (0..100); null when the system did not report a level.
    val levelPercent: Int? = null,
    // System estimate of the time until full; null when it is not charging or not known yet.
    val millisToFull: Long? = null,
)
