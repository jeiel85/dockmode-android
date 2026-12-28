package io.jeiel85.dockmode.data.settings

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.dockModeDataStore: DataStore<Preferences> by preferencesDataStore(name = "dockmode_settings")

class SettingsRepository(private val context: Context) {

    // A read failure (I/O error, corrupted file) must not crash the screens collecting settings;
    // fall back to defaults for this read and keep the stored file untouched.
    val settings: Flow<DockModeSettings> = context.dockModeDataStore.data.catch { error ->
        if (error is IOException) {
            Log.w(TAG, "Failed to read settings, using defaults", error)
            emit(emptyPreferences())
        } else {
            throw error
        }
    }.map { it.toSettings() }

    suspend fun setPage(page: StandbyPage) = put { it[SettingsKeys.Page] = page.name }

    suspend fun setFace(face: ClockFace) = put { it[SettingsKeys.Face] = face.name }

    suspend fun setAccent(accent: Accent) = put { it[SettingsKeys.AccentColor] = accent.name }

    suspend fun setCurrentWidget(side: WidgetSide, kind: WidgetKind) = put {
        it[if (side == WidgetSide.Left) SettingsKeys.LeftWidget else SettingsKeys.RightWidget] = kind.name
    }

    /** Adds or removes [kind] on one side. The last widget of a side cannot be removed. */
    suspend fun toggleWidget(side: WidgetSide, kind: WidgetKind) = put { prefs ->
        val current = prefs.toSettings().widgets(side)
        val next = if (kind in current) current - kind else current + kind
        if (next.isNotEmpty()) {
            val key = if (side == WidgetSide.Left) SettingsKeys.LeftWidgets else SettingsKeys.RightWidgets
            prefs[key] = next.joinToString(",") { it.name }
        }
    }

    suspend fun setNightMode(mode: NightMode) = put { it[SettingsKeys.Night] = mode.name }

    suspend fun setNightLux(lux: Int) = put { it[SettingsKeys.NightLux] = lux }

    suspend fun setBurnInGuard(enabled: Boolean) = put { it[SettingsKeys.BurnInGuard] = enabled }

    suspend fun setKeepScreenOn(enabled: Boolean) = put { it[SettingsKeys.KeepScreenOn] = enabled }

    suspend fun setPhotos(uris: List<String>) = put { it[SettingsKeys.Photos] = uris.joinToString("\n") }

    private suspend fun put(change: (MutablePreferences) -> Unit) {
        context.dockModeDataStore.edit { change(it) }
    }

    private companion object {
        const val TAG = "SettingsRepository"
    }
}

internal object SettingsKeys {
    val Page = stringPreferencesKey("standby_page")
    val Face = stringPreferencesKey("clock_face")
    val AccentColor = stringPreferencesKey("accent")
    val LeftWidgets = stringPreferencesKey("left_widgets")
    val RightWidgets = stringPreferencesKey("right_widgets")
    val LeftWidget = stringPreferencesKey("left_widget")
    val RightWidget = stringPreferencesKey("right_widget")
    val Night = stringPreferencesKey("night")
    val Photos = stringPreferencesKey("photos")

    // Shared with 1.x.
    val NightLux = intPreferencesKey("sensor_sensitivity_lux")
    val BurnInGuard = booleanPreferencesKey("burn_in_guard")
    val KeepScreenOn = booleanPreferencesKey("keep_screen_on")

    // Written by 1.x only.
    val LegacyClockStyle = stringPreferencesKey("clock_style")
    val LegacyThemeId = stringPreferencesKey("selected_theme_id")
    val LegacyShowCalendar = booleanPreferencesKey("show_calendar")
}

internal fun Preferences.toSettings(): DockModeSettings {
    val defaults = DockModeSettings()
    val legacyStyle = this[SettingsKeys.LegacyClockStyle]
    val left = this[SettingsKeys.LeftWidgets].toWidgets() ?: defaults.leftWidgets
    val right = this[SettingsKeys.RightWidgets].toWidgets() ?: defaultRightWidgets()
    return DockModeSettings(
        page = this[SettingsKeys.Page].toEnum<StandbyPage>() ?: LegacySettings.page(legacyStyle) ?: defaults.page,
        face = this[SettingsKeys.Face].toEnum<ClockFace>() ?: LegacySettings.face(legacyStyle) ?: defaults.face,
        accent = this[SettingsKeys.AccentColor].toEnum<Accent>()
            ?: LegacySettings.accent(this[SettingsKeys.LegacyThemeId])
            ?: defaults.accent,
        leftWidgets = left,
        rightWidgets = right,
        leftWidget = this[SettingsKeys.LeftWidget].toWidgetIn(left),
        rightWidget = this[SettingsKeys.RightWidget].toWidgetIn(right),
        nightMode = this[SettingsKeys.Night].toEnum<NightMode>() ?: defaults.nightMode,
        nightLux = this[SettingsKeys.NightLux] ?: defaults.nightLux,
        burnInGuard = this[SettingsKeys.BurnInGuard] ?: defaults.burnInGuard,
        keepScreenOn = this[SettingsKeys.KeepScreenOn] ?: defaults.keepScreenOn,
        photos = this[SettingsKeys.Photos]?.split("\n")?.filter { it.isNotBlank() }.orEmpty(),
    )
}

/** Someone who turned events off in 1.x should not get them back after the update. */
private fun Preferences.defaultRightWidgets(): List<WidgetKind> {
    val widgets = DockModeSettings().rightWidgets
    return if (this[SettingsKeys.LegacyShowCalendar] == false) widgets - WidgetKind.Agenda else widgets
}

private fun String?.toWidgetIn(widgets: List<WidgetKind>): WidgetKind =
    toEnum<WidgetKind>()?.takeIf { it in widgets } ?: widgets.first()

private inline fun <reified T : Enum<T>> String?.toEnum(): T? = enumValues<T>().firstOrNull { it.name == this }

private fun String?.toWidgets(): List<WidgetKind>? =
    this?.split(",")?.mapNotNull { it.toEnum<WidgetKind>() }?.distinct()?.takeIf { it.isNotEmpty() }
