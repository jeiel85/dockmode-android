package io.jeiel85.dockmode.util

import io.jeiel85.dockmode.domain.model.ClockStyle

// What the photo frame can offer while photo access is missing.
enum class GalleryPermissionPrompt {
    // A tap on the standby screen opens the system permission dialog.
    TapToAllow,

    // The request was refused in this session; only the system app settings can change it now.
    OpenSystemSettings,

    // Running as a screen saver, which cannot show a permission dialog.
    StartFromApp,
}

object GalleryPermission {
    // True when a tap should ask for photo access instead of closing the standby screen.
    fun shouldRequestOnTap(
        clockStyle: ClockStyle,
        hasPermission: Boolean,
        prompt: GalleryPermissionPrompt,
    ): Boolean = clockStyle == ClockStyle.PhotoFrame &&
        !hasPermission &&
        prompt == GalleryPermissionPrompt.TapToAllow
}
