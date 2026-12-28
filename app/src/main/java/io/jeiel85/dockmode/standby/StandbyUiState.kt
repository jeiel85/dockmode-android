package io.jeiel85.dockmode.standby

import androidx.compose.runtime.Immutable
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.util.CalendarPanelState

@Immutable
data class StandbyUiState(
    val settings: DockModeSettings = DockModeSettings(),
    val battery: BatteryStatus = BatteryStatus(),
    val calendar: CalendarPanelState = CalendarPanelState.Loading,
    val events: List<CalendarEventSummary> = emptyList(),
    val nextEvent: CalendarEventSummary? = null,
    val nextAlarmMillis: Long? = null,
    val isNight: Boolean = false,
)

enum class StandbyLaunchMode {
    Activity,
    Dream,
}
