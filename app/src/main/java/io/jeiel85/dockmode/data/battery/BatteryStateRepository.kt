package io.jeiel85.dockmode.data.battery

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.ChargingState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlin.math.roundToInt

class BatteryStateRepository(private val context: Context) {
    fun observeBatteryStatus(): Flow<BatteryStatus> = callbackFlow {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(intent.toBatteryStatus().withTimeToFull())
            }
        }
        val sticky = context.registerReceiver(receiver, filter)
        trySend(sticky.toBatteryStatus().withTimeToFull())
        awaitClose { runCatching { context.unregisterReceiver(receiver) } }
    }.distinctUntilChanged()

    private fun BatteryStatus.withTimeToFull(): BatteryStatus {
        if (chargingState != ChargingState.Charging || Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return this
        val manager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        // -1 when the system cannot estimate it yet, 0 right before it reports full.
        return copy(millisToFull = manager.computeChargeTimeRemaining().takeIf { it > 0L })
    }

    fun observeChargingState(): Flow<ChargingState> =
        observeBatteryStatus().map { it.chargingState }.distinctUntilChanged()

    fun currentChargingState(): ChargingState {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val sticky = context.registerReceiver(null, filter)
        return sticky.toChargingState()
    }
}

internal fun Intent?.toChargingState(): ChargingState {
    if (this == null) return ChargingState.Unknown
    val status = getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    return BatteryStatusMapper.map(status)
}

internal fun Intent?.toBatteryStatus(): BatteryStatus {
    if (this == null) return BatteryStatus()
    return BatteryStatus(
        chargingState = toChargingState(),
        levelPercent = BatteryLevelMapper.percent(
            level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1),
            scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1),
        ),
    )
}

internal object BatteryStatusMapper {
    fun map(status: Int): ChargingState = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> ChargingState.Charging
        BatteryManager.BATTERY_STATUS_FULL -> ChargingState.Full
        BatteryManager.BATTERY_STATUS_DISCHARGING,
        BatteryManager.BATTERY_STATUS_NOT_CHARGING,
        -> ChargingState.Discharging
        else -> ChargingState.Unknown
    }
}

internal object BatteryLevelMapper {
    // EXTRA_LEVEL is relative to EXTRA_SCALE; both are -1 when the broadcast carries no level.
    fun percent(level: Int, scale: Int): Int? {
        if (level < 0 || scale <= 0) return null
        return (level * 100f / scale).roundToInt().coerceIn(0, 100)
    }
}
