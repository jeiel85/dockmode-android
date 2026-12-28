package io.jeiel85.dockmode.data.settings

import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.StandbyPage

/**
 * Maps the choices stored by 1.x (eight fixed styles and six themes) to the closest 2.0 screen.
 * The old keys are only read, so going back to 1.x keeps working.
 */
internal object LegacySettings {
    fun page(clockStyle: String?): StandbyPage? = when (clockStyle) {
        "CalendarFocus", "SplitDashboard", "BatteryDock" -> StandbyPage.Widgets
        "PhotoFrame" -> StandbyPage.Photos
        "Minimal", "Digital", "WarmBedside", "OledNight" -> StandbyPage.Clock
        else -> null
    }

    fun face(clockStyle: String?): ClockFace? = when (clockStyle) {
        "WarmBedside" -> ClockFace.Serif
        "Digital" -> ClockFace.Flip
        "Minimal", "OledNight" -> ClockFace.Bold
        else -> null
    }

    fun accent(themeId: String?): Accent? = when (themeId) {
        "midnight_glass", "material_you" -> Accent.Azure
        "warm_bedside" -> Accent.Amber
        "aurora_gradient" -> Accent.Violet
        "oled_pure_black", "paper_calendar" -> Accent.Ivory
        else -> null
    }
}
