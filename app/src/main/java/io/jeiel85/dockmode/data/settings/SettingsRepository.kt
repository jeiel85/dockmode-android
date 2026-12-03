package io.jeiel85.dockmode.data.settings

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.jeiel85.dockmode.domain.model.ClockStyle
import io.jeiel85.dockmode.domain.model.DockModeSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dockModeDataStore: DataStore<Preferences> by preferencesDataStore(name = "dockmode_settings")

class SettingsRepository(private val context: Context) {
    private object Keys {
        val ClockStyleKey = stringPreferencesKey("clock_style")
        val SelectedThemeIdKey = stringPreferencesKey("selected_theme_id")
        val ShowCalendar = booleanPreferencesKey("show_calendar")
        val NightMode = booleanPreferencesKey("night_mode")
        val BurnInGuard = booleanPreferencesKey("burn_in_guard")
        val KeepScreenOn = booleanPreferencesKey("keep_screen_on")
        val AutoNightModeBySensor = booleanPreferencesKey("auto_night_mode_by_sensor")
        val SensorSensitivityLux = intPreferencesKey("sensor_sensitivity_lux")
    }

    // A read failure (I/O error, corrupted file) must not crash the screens collecting settings;
    // fall back to defaults for this read and keep the stored file untouched.
    val settings: Flow<DockModeSettings> = context.dockModeDataStore.data.catch { error ->
        if (error is IOException) {
            Log.w(TAG, "Failed to read settings, using defaults", error)
            emit(emptyPreferences())
        } else {
            throw error
        }
    }.map { prefs ->
        DockModeSettings(
            clockStyle = prefs[Keys.ClockStyleKey]?.toClockStyle() ?: ClockStyle.Minimal,
            selectedThemeId = prefs[Keys.SelectedThemeIdKey] ?: "midnight_glass",
            showCalendar = prefs[Keys.ShowCalendar] ?: true,
            nightMode = prefs[Keys.NightMode] ?: true,
            burnInGuard = prefs[Keys.BurnInGuard] ?: true,
            keepScreenOn = prefs[Keys.KeepScreenOn] ?: true,
            autoNightModeByLightSensor = prefs[Keys.AutoNightModeBySensor] ?: false,
            lightSensorSensitivityLux = prefs[Keys.SensorSensitivityLux] ?: 10,
        )
    }

    suspend fun setClockStyle(style: ClockStyle) {
        context.dockModeDataStore.edit { it[Keys.ClockStyleKey] = style.name }
    }

    suspend fun setSelectedThemeId(themeId: String) {
        context.dockModeDataStore.edit { it[Keys.SelectedThemeIdKey] = themeId }
    }

    suspend fun setAutoNightModeBySensor(enabled: Boolean) {
        context.dockModeDataStore.edit { it[Keys.AutoNightModeBySensor] = enabled }
    }

    suspend fun setSensorSensitivityLux(lux: Int) {
        context.dockModeDataStore.edit { it[Keys.SensorSensitivityLux] = lux }
    }

    suspend fun setShowCalendar(enabled: Boolean) {
        context.dockModeDataStore.edit { it[Keys.ShowCalendar] = enabled }
    }

    suspend fun setNightMode(enabled: Boolean) {
        context.dockModeDataStore.edit { it[Keys.NightMode] = enabled }
    }

    suspend fun setBurnInGuard(enabled: Boolean) {
        context.dockModeDataStore.edit { it[Keys.BurnInGuard] = enabled }
    }

    suspend fun setKeepScreenOn(enabled: Boolean) {
        context.dockModeDataStore.edit { it[Keys.KeepScreenOn] = enabled }
    }

    private companion object {
        const val TAG = "SettingsRepository"
    }

    private fun String.toClockStyle(): ClockStyle =
        runCatching { ClockStyle.valueOf(this) }.getOrDefault(ClockStyle.Minimal)
}
