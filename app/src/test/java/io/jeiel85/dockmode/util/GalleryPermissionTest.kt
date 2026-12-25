package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.ClockStyle
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GalleryPermissionTest {

    @Test
    fun `tap asks for photo access in the photo frame when the dialog can be shown`() {
        assertTrue(
            GalleryPermission.shouldRequestOnTap(
                clockStyle = ClockStyle.PhotoFrame,
                hasPermission = false,
                prompt = GalleryPermissionPrompt.TapToAllow,
            ),
        )
    }

    @Test
    fun `tap closes the screen once photo access is granted`() {
        assertFalse(
            GalleryPermission.shouldRequestOnTap(
                clockStyle = ClockStyle.PhotoFrame,
                hasPermission = true,
                prompt = GalleryPermissionPrompt.TapToAllow,
            ),
        )
    }

    @Test
    fun `tap closes the screen after the request was refused`() {
        assertFalse(
            GalleryPermission.shouldRequestOnTap(
                clockStyle = ClockStyle.PhotoFrame,
                hasPermission = false,
                prompt = GalleryPermissionPrompt.OpenSystemSettings,
            ),
        )
    }

    @Test
    fun `tap closes the screen saver which cannot show a permission dialog`() {
        assertFalse(
            GalleryPermission.shouldRequestOnTap(
                clockStyle = ClockStyle.PhotoFrame,
                hasPermission = false,
                prompt = GalleryPermissionPrompt.StartFromApp,
            ),
        )
    }

    @Test
    fun `other styles never ask for photo access`() {
        ClockStyle.values().filter { it != ClockStyle.PhotoFrame }.forEach { style ->
            assertFalse(
                GalleryPermission.shouldRequestOnTap(
                    clockStyle = style,
                    hasPermission = false,
                    prompt = GalleryPermissionPrompt.TapToAllow,
                ),
            )
        }
    }
}
