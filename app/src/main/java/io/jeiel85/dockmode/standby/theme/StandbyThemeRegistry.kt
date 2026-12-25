package io.jeiel85.dockmode.standby.theme

import androidx.compose.ui.graphics.Color
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.StandbyThemePreset

object StandbyThemeRegistry {
    val MidnightGlass = StandbyThemePreset(
        id = "midnight_glass",
        displayNameRes = R.string.theme_midnight_glass,
        backgroundColor = Color(0xFF070714),
        textColor = Color(0xFFE2E8F0),
        secondaryTextColor = Color(0xFF94A3B8),
        accentColor = Color(0xFF3B82F6),
        cardColor = Color(0x1F1E293B),
        isLowBrightness = false,
    )

    val WarmBedside = StandbyThemePreset(
        id = "warm_bedside",
        displayNameRes = R.string.theme_warm_bedside,
        backgroundColor = Color(0xFF0F0800),
        textColor = Color(0xFFD97706),
        secondaryTextColor = Color(0xFFB45309),
        accentColor = Color(0xFFF59E0B),
        cardColor = Color(0x1578350F),
        isLowBrightness = true,
    )

    val OledPureBlack = StandbyThemePreset(
        id = "oled_pure_black",
        displayNameRes = R.string.theme_oled_pure_black,
        backgroundColor = Color.Black,
        textColor = Color(0xFF7F1D1D),
        secondaryTextColor = Color(0xFF450A0A),
        accentColor = Color(0xFFDC2626),
        cardColor = Color.Black,
        isLowBrightness = true,
    )

    val AuroraGradient = StandbyThemePreset(
        id = "aurora_gradient",
        displayNameRes = R.string.theme_aurora_gradient,
        backgroundColor = Color(0xFF03001E), // Radial/Linear gradient will be drawn dynamically based on this
        textColor = Color.White,
        secondaryTextColor = Color(0xFFCBD5E1),
        accentColor = Color(0xFF8A2387),
        cardColor = Color(0x221E1B4B),
        isLowBrightness = false,
    )

    val PaperCalendar = StandbyThemePreset(
        id = "paper_calendar",
        displayNameRes = R.string.theme_paper_calendar,
        backgroundColor = Color(0xFFF5F5F4),
        textColor = Color(0xFF1C1917),
        secondaryTextColor = Color(0xFF78716C),
        accentColor = Color(0xFFD97706),
        cardColor = Color(0xFFE7E5E4),
        isLowBrightness = false,
    )

    val MaterialYou = StandbyThemePreset(
        id = "material_you",
        displayNameRes = R.string.theme_material_you,
        backgroundColor = Color(0xFF1C1B1F),
        textColor = Color(0xFFE6E1E5),
        secondaryTextColor = Color(0xFFCAC4D0),
        accentColor = Color(0xFFD0BCFF),
        cardColor = Color(0xFF49454F),
        isLowBrightness = false,
    )

    val themes = listOf(
        MidnightGlass,
        WarmBedside,
        OledPureBlack,
        AuroraGradient,
        PaperCalendar,
        MaterialYou,
    )

    fun findById(id: String?): StandbyThemePreset =
        themes.firstOrNull { it.id == id } ?: MidnightGlass
}
