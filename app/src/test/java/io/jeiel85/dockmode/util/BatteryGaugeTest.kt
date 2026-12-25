package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.ChargingState
import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryGaugeTest {

    @Test
    fun `sweep follows the reported level regardless of charging state`() {
        assertEquals(0f, BatteryGauge.sweepAngle(0, ChargingState.Discharging), DELTA)
        assertEquals(90f, BatteryGauge.sweepAngle(25, ChargingState.Charging), DELTA)
        assertEquals(295.2f, BatteryGauge.sweepAngle(82, ChargingState.Discharging), DELTA)
        assertEquals(360f, BatteryGauge.sweepAngle(100, ChargingState.Full), DELTA)
    }

    @Test
    fun `charging does not inflate a low level`() {
        assertEquals(36f, BatteryGauge.sweepAngle(10, ChargingState.Charging), DELTA)
    }

    @Test
    fun `without a level the ring is full only when the battery is full`() {
        assertEquals(360f, BatteryGauge.sweepAngle(null, ChargingState.Full), DELTA)
        assertEquals(0f, BatteryGauge.sweepAngle(null, ChargingState.Charging), DELTA)
        assertEquals(0f, BatteryGauge.sweepAngle(null, ChargingState.Discharging), DELTA)
        assertEquals(0f, BatteryGauge.sweepAngle(null, ChargingState.Unknown), DELTA)
    }

    @Test
    fun `out of range levels are clamped`() {
        assertEquals(360f, BatteryGauge.sweepAngle(140, ChargingState.Charging), DELTA)
        assertEquals(0f, BatteryGauge.sweepAngle(-5, ChargingState.Charging), DELTA)
    }

    private companion object {
        const val DELTA = 0.001f
    }
}
