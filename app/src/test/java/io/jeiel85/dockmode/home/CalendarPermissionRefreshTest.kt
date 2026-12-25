package io.jeiel85.dockmode.home

import io.jeiel85.dockmode.domain.model.CalendarPermissionState
import org.junit.Assert.assertEquals
import org.junit.Test

class CalendarPermissionRefreshTest {

    @Test
    fun `granted permission wins from every previous state`() {
        CalendarPermissionState.values().forEach { previous ->
            assertEquals(CalendarPermissionState.Granted, previous.afterRefresh(hasPermission = true))
        }
    }

    @Test
    fun `permission revoked in system settings is no longer shown as granted`() {
        assertEquals(
            CalendarPermissionState.NotRequested,
            CalendarPermissionState.Granted.afterRefresh(hasPermission = false),
        )
    }

    @Test
    fun `unknown and not requested become not requested without permission`() {
        assertEquals(
            CalendarPermissionState.NotRequested,
            CalendarPermissionState.Unknown.afterRefresh(hasPermission = false),
        )
        assertEquals(
            CalendarPermissionState.NotRequested,
            CalendarPermissionState.NotRequested.afterRefresh(hasPermission = false),
        )
    }

    @Test
    fun `a recorded denial is kept while the permission is still missing`() {
        assertEquals(
            CalendarPermissionState.Denied,
            CalendarPermissionState.Denied.afterRefresh(hasPermission = false),
        )
        assertEquals(
            CalendarPermissionState.PermanentlyDenied,
            CalendarPermissionState.PermanentlyDenied.afterRefresh(hasPermission = false),
        )
    }
}
