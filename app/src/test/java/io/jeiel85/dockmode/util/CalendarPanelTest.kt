package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.CalendarPermissionState
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarPanelTest {

    private fun resolve(
        showCalendar: Boolean = true,
        permissionState: CalendarPermissionState = CalendarPermissionState.Granted,
        isLoading: Boolean = false,
        loadFailed: Boolean = false,
        hasEvents: Boolean = false,
    ) = CalendarPanel.resolve(showCalendar, permissionState, isLoading, loadFailed, hasEvents)

    @Test
    fun `display off wins over every other state`() {
        assertEquals(
            CalendarPanelState.DisplayOff,
            resolve(showCalendar = false, loadFailed = true, hasEvents = true),
        )
    }

    @Test
    fun `failed load is reported instead of an empty day`() {
        assertEquals(CalendarPanelState.LoadFailed, resolve(loadFailed = true))
    }

    @Test
    fun `failed load stays visible while the retry is running`() {
        assertEquals(CalendarPanelState.LoadFailed, resolve(loadFailed = true, isLoading = true))
    }

    @Test
    fun `granted without events is an empty day`() {
        assertEquals(CalendarPanelState.Empty, resolve())
    }

    @Test
    fun `granted with events shows them`() {
        assertEquals(CalendarPanelState.Events, resolve(hasEvents = true))
    }

    @Test
    fun `periodic reload keeps the shown agenda or empty day`() {
        assertEquals(CalendarPanelState.Events, resolve(isLoading = true, hasEvents = true))
        assertEquals(CalendarPanelState.Empty, resolve(isLoading = true))
    }

    @Test
    fun `unknown permission is still loading`() {
        assertEquals(
            CalendarPanelState.Loading,
            resolve(permissionState = CalendarPermissionState.Unknown),
        )
    }

    @Test
    fun `first load after the permission was granted shows loading`() {
        assertEquals(
            CalendarPanelState.Loading,
            resolve(permissionState = CalendarPermissionState.NotRequested, isLoading = true),
        )
    }

    @Test
    fun `missing permission asks for it`() {
        listOf(
            CalendarPermissionState.NotRequested,
            CalendarPermissionState.Denied,
            CalendarPermissionState.PermanentlyDenied,
        ).forEach { permission ->
            assertEquals(CalendarPanelState.PermissionRequired, resolve(permissionState = permission))
        }
    }
}
