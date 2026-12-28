package io.jeiel85.dockmode.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.data.battery.BatteryStateRepository
import io.jeiel85.dockmode.data.calendar.CalendarRepository
import io.jeiel85.dockmode.data.settings.SettingsRepository
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.util.TickerFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val calendarGranted: Boolean,
    // The previews show the clock only; events are read when the standby screen itself opens.
    val preview: StandbyUiState,
)

class HomeViewModel(
    batteryStateRepository: BatteryStateRepository,
    private val calendarRepository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val calendarGranted = MutableStateFlow(calendarRepository.hasReadPermission())

    val now: StateFlow<Long> = TickerFlow.seconds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), System.currentTimeMillis())

    /** Null until the stored settings are read. */
    val uiState: StateFlow<HomeUiState?> = combine(
        settingsRepository.settings,
        batteryStateRepository.observeBatteryStatus(),
        calendarGranted,
    ) { settings, battery, granted ->
        HomeUiState(granted, StandbyUiState(settings = settings, battery = battery))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    /** The permission can change in the system settings while the app is in the background. */
    fun refreshPermission() {
        calendarGranted.value = calendarRepository.hasReadPermission()
    }

    /** Makes the clock the first screen; [onReady] runs once that is stored. */
    fun showClockPage(onReady: () -> Unit) {
        viewModelScope.launch {
            settingsRepository.setPage(StandbyPage.Clock)
            onReady()
        }
    }

    suspend fun storedFace(): ClockFace = settingsRepository.settings.first().face

    fun setFace(face: ClockFace) = save {
        setFace(face)
        // Choosing a face here means wanting to see it when the standby screen starts.
        setPage(StandbyPage.Clock)
    }

    fun setAccent(accent: Accent) = save { setAccent(accent) }

    fun setPhotos(uris: List<String>) = save { setPhotos(uris) }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settingsRepository.change() }
    }

    private companion object {
        const val STOP_MILLIS = 5_000L
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                "Unknown ViewModel class: $modelClass"
            }
            return HomeViewModel(
                container.batteryStateRepository,
                container.calendarRepository,
                container.settingsRepository,
            ) as T
        }
    }
}
