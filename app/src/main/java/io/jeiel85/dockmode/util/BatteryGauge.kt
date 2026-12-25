package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.ChargingState

object BatteryGauge {
    private const val FULL_SWEEP = 360f

    /**
     * Sweep angle of the battery ring. Follows the reported level; without a level the ring is only
     * drawn full when the system says the battery is full, and stays empty otherwise.
     */
    fun sweepAngle(levelPercent: Int?, chargingState: ChargingState): Float = when {
        levelPercent != null -> FULL_SWEEP * levelPercent.coerceIn(0, 100) / 100f
        chargingState == ChargingState.Full -> FULL_SWEEP
        else -> 0f
    }
}
