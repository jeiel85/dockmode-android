package io.jeiel85.dockmode.data.screensaver

import android.content.Context
import android.provider.Settings
import android.util.Log

enum class ScreenSaverStatus { Selected, NotSelected, Unknown }

/** Whether the system starts DockMode by itself while charging. Some systems do not let apps read this. */
fun readScreenSaverStatus(context: Context): ScreenSaverStatus = try {
    val resolver = context.contentResolver
    val enabled = Settings.Secure.getInt(resolver, "screensaver_enabled", 0) == 1
    val chosen = Settings.Secure.getString(resolver, "screensaver_components").orEmpty()
    val selected = enabled && chosen.contains(context.packageName + "/")
    if (selected) ScreenSaverStatus.Selected else ScreenSaverStatus.NotSelected
} catch (error: SecurityException) {
    Log.i("ScreenSaverStatus", "Screen saver setting is not readable", error)
    ScreenSaverStatus.Unknown
}
