package io.jeiel85.dockmode.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import io.jeiel85.dockmode.domain.model.Accent

val Ink = Color(0xFF000000)
val Panel = Color(0xFF141416)
val PanelRaised = Color(0xFF1F1F23)
val Paper = Color(0xFFF5F3EF)
val PaperDim = Color(0xFF9C9A96)
val PaperFaint = Color(0xFF56555A)
val Good = Color(0xFF4CD787)
val Danger = Color(0xFFFF6B5E)

/** Three steps of one hue: the colour itself, a light tint, and a dark tone for backgrounds. */
@Immutable
data class AccentColors(val main: Color, val soft: Color, val deep: Color)

fun Accent.colors(): AccentColors = when (this) {
    Accent.Ivory -> AccentColors(Color(0xFFF4EFE6), Color(0xFFCBC3B4), Color(0xFF2B2824))
    Accent.Amber -> AccentColors(Color(0xFFFFAE34), Color(0xFFFFD9A0), Color(0xFF3A2503))
    Accent.Coral -> AccentColors(Color(0xFFFF6A48), Color(0xFFFFB8A6), Color(0xFF3D140A))
    Accent.Rose -> AccentColors(Color(0xFFFF5F8F), Color(0xFFFFB9CE), Color(0xFF3B0F20))
    Accent.Violet -> AccentColors(Color(0xFF9D7FFF), Color(0xFFD2C5FF), Color(0xFF1E1546))
    Accent.Azure -> AccentColors(Color(0xFF4DA3FF), Color(0xFFB4D8FF), Color(0xFF0A2140))
    Accent.Mint -> AccentColors(Color(0xFF3FDCB2), Color(0xFFB2F2DF), Color(0xFF07302A))
    Accent.Lime -> AccentColors(Color(0xFFC8F04F), Color(0xFFE6F9B3), Color(0xFF283208))
}
