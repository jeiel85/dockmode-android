package io.jeiel85.dockmode.data.settings

import androidx.datastore.preferences.core.mutablePreferencesOf
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SettingsMappingTest {
    @Test
    fun `empty store gives defaults`() {
        assertEquals(DockModeSettings(), mutablePreferencesOf().toSettings())
    }

    @Test
    fun `choices from 1 x carry over`() {
        val settings = mutablePreferencesOf(
            SettingsKeys.LegacyClockStyle to "WarmBedside",
            SettingsKeys.LegacyThemeId to "aurora_gradient",
            SettingsKeys.LegacyShowCalendar to false,
            SettingsKeys.NightLux to 5,
        ).toSettings()
        assertEquals(StandbyPage.Clock, settings.page)
        assertEquals(ClockFace.Serif, settings.face)
        assertEquals(Accent.Violet, settings.accent)
        assertEquals(5, settings.nightLux)
        assertFalse(WidgetKind.Agenda in settings.rightWidgets)
    }

    @Test
    fun `new choices win over 1 x values`() {
        val settings = mutablePreferencesOf(
            SettingsKeys.LegacyClockStyle to "PhotoFrame",
            SettingsKeys.Page to "Widgets",
        ).toSettings()
        assertEquals(StandbyPage.Widgets, settings.page)
    }

    @Test
    fun `unknown or removed widgets do not leave an empty side`() {
        val settings = mutablePreferencesOf(
            SettingsKeys.LeftWidgets to "Gone,Nothing",
            SettingsKeys.RightWidgets to "Battery,Gone,Battery",
            SettingsKeys.RightWidget to "Month",
        ).toSettings()
        assertEquals(DockModeSettings.DEFAULT_LEFT, settings.leftWidgets)
        assertEquals(listOf(WidgetKind.Battery), settings.rightWidgets)
        assertEquals(WidgetKind.Battery, settings.rightWidget)
    }
}
