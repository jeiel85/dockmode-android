package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.CalendarPermissionState

enum class CalendarPanelState {
    DisplayOff,
    Loading,
    PermissionRequired,
    LoadFailed,
    Empty,
    Events,
}

object CalendarPanel {
    /**
     * Decides what the standby calendar panel shows. A failed load must not look like an empty day,
     * and a periodic reload must not replace an already shown agenda with a loading message.
     */
    fun resolve(
        showCalendar: Boolean,
        permissionState: CalendarPermissionState,
        isLoading: Boolean,
        loadFailed: Boolean,
        hasEvents: Boolean,
    ): CalendarPanelState = when {
        !showCalendar -> CalendarPanelState.DisplayOff
        permissionState == CalendarPermissionState.Granted -> when {
            loadFailed -> CalendarPanelState.LoadFailed
            hasEvents -> CalendarPanelState.Events
            else -> CalendarPanelState.Empty
        }
        permissionState == CalendarPermissionState.Unknown || isLoading -> CalendarPanelState.Loading
        else -> CalendarPanelState.PermissionRequired
    }
}
