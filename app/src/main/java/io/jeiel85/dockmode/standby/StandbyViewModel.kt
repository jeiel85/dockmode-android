package io.jeiel85.dockmode.standby

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.data.battery.BatteryStateRepository
import io.jeiel85.dockmode.data.calendar.CalendarRepository
import io.jeiel85.dockmode.data.gallery.GalleryRepository
import io.jeiel85.dockmode.data.sensor.LightSensorRepository
import io.jeiel85.dockmode.data.settings.SettingsRepository
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.CalendarPermissionState
import io.jeiel85.dockmode.domain.model.ClockStyle
import io.jeiel85.dockmode.util.CalendarFilters
import io.jeiel85.dockmode.util.CalendarRefreshPolicy
import io.jeiel85.dockmode.util.TickerFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.launch

class StandbyViewModel(
    private val batteryStateRepository: BatteryStateRepository,
    private val calendarRepository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
    private val galleryRepository: GalleryRepository,
    private val lightSensorRepository: LightSensorRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(StandbyUiState())
    val uiState: StateFlow<StandbyUiState> = _uiState.asStateFlow()

    // Events of the loaded local day; null while no calendar data is available.
    private var calendarEvents: List<CalendarEventSummary>? = null
    private var lastCalendarLoadMillis: Long? = null
    private var lastCalendarLoadDayStart: Long? = null
    private var calendarLoadInFlight = false

    init {
        combine(
            TickerFlow.seconds(),
            batteryStateRepository.observeBatteryStatus(),
            settingsRepository.settings,
            observeAmbientLux(),
        ) { now, battery, settings, lux ->
            val isNightActive = settings.autoNightModeByLightSensor &&
                lux <= settings.lightSensorSensitivityLux
            val events = calendarEvents
            _uiState.value.copy(
                todayEvents = events?.let { CalendarFilters.todayEvents(it, now) } ?: _uiState.value.todayEvents,
                nextEvent = if (events != null) CalendarFilters.nextEvent(events, now) else _uiState.value.nextEvent,
                nowMillis = now,
                chargingState = battery.chargingState,
                batteryLevelPercent = battery.levelPercent,
                clockStyle = settings.clockStyle,
                selectedThemeId = settings.selectedThemeId,
                showCalendar = settings.showCalendar,
                burnInGuard = settings.burnInGuard,
                keepScreenOn = settings.keepScreenOn,
                nightModeActiveBySensor = isNightActive,
            )
        }.onEach { state ->
            _uiState.value = state
            refreshCalendarIfStale(state.nowMillis)
        }.launchIn(viewModelScope)

        refreshCalendar()
        refreshGalleryPhotos()
    }

    // The light sensor is only listened to while the automatic night mode is switched on. The start value
    // keeps the clock running on devices whose sensor does not report until the light level changes.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeAmbientLux(): Flow<Float> = settingsRepository.settings
        .map { it.autoNightModeByLightSensor }
        .distinctUntilChanged()
        .flatMapLatest { enabled ->
            if (enabled) {
                lightSensorRepository.observeLightSensor().onStart { emit(BRIGHT_LUX) }
            } else {
                flowOf(BRIGHT_LUX)
            }
        }

    fun setClockStyle(style: ClockStyle) {
        viewModelScope.launch {
            settingsRepository.setClockStyle(style)
        }
    }

    fun setSelectedThemeId(themeId: String) {
        viewModelScope.launch {
            settingsRepository.setSelectedThemeId(themeId)
        }
    }

    fun refreshGalleryPhotos() {
        viewModelScope.launch {
            val hasPermission = galleryRepository.hasReadPermission()
            val images = if (hasPermission) {
                galleryRepository.loadLocalImages()
            } else {
                emptyList()
            }
            _uiState.value = _uiState.value.copy(
                localGalleryImages = images,
                galleryPermissionState = hasPermission,
            )
        }
    }

    private fun refreshCalendarIfStale(nowMillis: Long) {
        if (calendarLoadInFlight) return
        if (CalendarRefreshPolicy.shouldReload(nowMillis, lastCalendarLoadMillis, lastCalendarLoadDayStart)) {
            refreshCalendar()
        }
    }

    fun refreshCalendar() {
        val requestedAt = System.currentTimeMillis()
        calendarLoadInFlight = true
        lastCalendarLoadMillis = requestedAt
        lastCalendarLoadDayStart = CalendarFilters.localDayStart(requestedAt)
        viewModelScope.launch {
            try {
                loadCalendar(requestedAt)
            } finally {
                calendarLoadInFlight = false
            }
        }
    }

    private suspend fun loadCalendar(requestedAt: Long) {
        if (!calendarRepository.hasReadPermission()) {
            calendarEvents = null
            _uiState.value = _uiState.value.copy(
                calendarPermissionState = CalendarPermissionState.NotRequested,
                todayEvents = emptyList(),
                nextEvent = null,
                calendarLoadFailed = false,
                isLoadingEvents = false,
            )
            return
        }
        _uiState.value = _uiState.value.copy(isLoadingEvents = true)
        val result = calendarRepository.loadTodayEvents(requestedAt)
        val now = System.currentTimeMillis()
        result.onSuccess { events ->
            calendarEvents = events
            _uiState.value = _uiState.value.copy(
                calendarPermissionState = CalendarPermissionState.Granted,
                todayEvents = CalendarFilters.todayEvents(events, now),
                nextEvent = CalendarFilters.nextEvent(events, now),
                calendarLoadFailed = false,
                isLoadingEvents = false,
            )
        }.onFailure { error ->
            Log.w(TAG, "Failed to load calendar events", error)
            // Do not keep showing a previous day's agenda when the reload fails.
            calendarEvents = null
            _uiState.value = _uiState.value.copy(
                calendarPermissionState = CalendarPermissionState.Granted,
                todayEvents = emptyList(),
                nextEvent = null,
                calendarLoadFailed = true,
                isLoadingEvents = false,
            )
        }
    }

    private companion object {
        const val TAG = "StandbyViewModel"
        const val BRIGHT_LUX = 999f
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(StandbyViewModel::class.java)) {
                "Unknown ViewModel class: $modelClass"
            }
            return StandbyViewModel(
                container.batteryStateRepository,
                container.calendarRepository,
                container.settingsRepository,
                container.galleryRepository,
                container.lightSensorRepository,
            ) as T
        }
    }
}
