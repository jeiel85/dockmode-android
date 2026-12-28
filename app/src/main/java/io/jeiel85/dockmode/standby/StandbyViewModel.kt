package io.jeiel85.dockmode.standby

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.data.alarm.NextAlarmRepository
import io.jeiel85.dockmode.data.battery.BatteryStateRepository
import io.jeiel85.dockmode.data.calendar.CalendarRepository
import io.jeiel85.dockmode.data.sensor.LightSensorRepository
import io.jeiel85.dockmode.data.settings.SettingsRepository
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.CalendarPermissionState
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide
import io.jeiel85.dockmode.util.CalendarFilters
import io.jeiel85.dockmode.util.CalendarPanel
import io.jeiel85.dockmode.util.CalendarRefreshPolicy
import io.jeiel85.dockmode.util.NightGate
import io.jeiel85.dockmode.util.TickerFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StandbyViewModel(
    batteryStateRepository: BatteryStateRepository,
    nextAlarmRepository: NextAlarmRepository,
    private val calendarRepository: CalendarRepository,
    private val settingsRepository: SettingsRepository,
    private val lightSensorRepository: LightSensorRepository,
) : ViewModel() {

    private data class CalendarData(
        val permission: CalendarPermissionState = CalendarPermissionState.Unknown,
        // Events of the loaded local day; null while no calendar data is available.
        val events: List<CalendarEventSummary>? = null,
        val loading: Boolean = false,
        val failed: Boolean = false,
    )

    private val calendar = MutableStateFlow(CalendarData())
    private var lastCalendarLoadMillis: Long? = null
    private var lastCalendarLoadDayStart: Long? = null
    private var calendarLoadInFlight = false
    private val nightGate = NightGate()

    /** Wall clock, once a second. Kept apart from [uiState] so that a tick does not rebuild the whole screen. */
    val now: StateFlow<Long> = TickerFlow.seconds()
        .onEach(::refreshCalendarIfStale)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), System.currentTimeMillis())

    private val device = combine(
        batteryStateRepository.observeBatteryStatus(),
        nextAlarmRepository.observe(),
    ) { battery, alarm -> battery to alarm }

    /** Null until the stored settings are read, so the screen never flashes the default face first. */
    val uiState: StateFlow<StandbyUiState?> = combine(
        settingsRepository.settings,
        device,
        calendar,
        observeNight(),
        now.map { it / MINUTE_MILLIS * MINUTE_MILLIS }.distinctUntilChanged(),
    ) { settings, (battery, alarm), calendar, isNight, minute ->
        // Removing the event widget also takes event titles off the clock faces.
        val events = calendar.events.takeIf { settings.showsEvents() }
        val today = events?.let { CalendarFilters.todayEvents(it, minute) }.orEmpty()
        StandbyUiState(
            settings = settings,
            battery = battery,
            calendar = CalendarPanel.resolve(
                permissionState = calendar.permission,
                isLoading = calendar.loading,
                loadFailed = calendar.failed,
                hasEvents = today.isNotEmpty(),
            ),
            events = today,
            nextEvent = events?.let { CalendarFilters.nextEvent(it, minute) },
            nextAlarmMillis = alarm,
            isNight = isNight,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    private fun DockModeSettings.showsEvents() = WidgetKind.Agenda in leftWidgets || WidgetKind.Agenda in rightWidgets

    // The light sensor is only listened to while the automatic night mode is on. Sensors report changes only,
    // so the last value is checked again on every tick.
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeNight(): Flow<Boolean> = settingsRepository.settings
        .map { it.nightMode to it.nightLux }
        .distinctUntilChanged()
        .flatMapLatest { (mode, threshold) ->
            when (mode) {
                NightMode.Off -> flowOf(false).onStart { nightGate.reset() }
                NightMode.Always -> flowOf(true)
                NightMode.Auto -> combine(lightSensorRepository.observeLightSensor(), now) { lux, now ->
                    nightGate.update(lux, threshold, now)
                }.onStart { emit(nightGate.isNight) }
            }
        }
        .distinctUntilChanged()

    fun setPage(page: StandbyPage) = save { setPage(page) }

    fun setFace(face: ClockFace) = save { setFace(face) }

    fun setAccent(accent: Accent) = save { setAccent(accent) }

    fun setCurrentWidget(side: WidgetSide, kind: WidgetKind) = save { setCurrentWidget(side, kind) }

    fun toggleWidget(side: WidgetSide, kind: WidgetKind) = save { toggleWidget(side, kind) }

    fun setNightMode(mode: NightMode) = save { setNightMode(mode) }

    fun setPhotos(uris: List<String>) = save { setPhotos(uris) }

    private fun save(change: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settingsRepository.change() }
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
            calendar.value = CalendarData(CalendarPermissionState.NotRequested)
            return
        }
        calendar.value = calendar.value.copy(loading = true)
        calendarRepository.loadTodayEvents(requestedAt).onSuccess { events ->
            calendar.value = CalendarData(CalendarPermissionState.Granted, events)
        }.onFailure { error ->
            Log.w(TAG, "Failed to load calendar events", error)
            // Do not keep showing a previous day's agenda when the reload fails.
            calendar.value = CalendarData(CalendarPermissionState.Granted, failed = true)
        }
    }

    private companion object {
        const val TAG = "StandbyViewModel"
        const val MINUTE_MILLIS = 60_000L
        const val STOP_MILLIS = 5_000L
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            require(modelClass.isAssignableFrom(StandbyViewModel::class.java)) {
                "Unknown ViewModel class: $modelClass"
            }
            return StandbyViewModel(
                container.batteryStateRepository,
                container.nextAlarmRepository,
                container.calendarRepository,
                container.settingsRepository,
                container.lightSensorRepository,
            ) as T
        }
    }
}
