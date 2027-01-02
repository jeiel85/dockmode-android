package io.jeiel85.dockmode.standby.faces

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.RollingDigits
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink

/** Digits as large as the screen: readable from the other side of the room. */
@Composable
fun BoldFace(clock: StandbyClock, colors: AccentColors, state: StandbyUiState, modifier: Modifier = Modifier) {
    val time by clock.rememberMinuteTime()
    val glyphs = rememberDigitGlyphs(R.font.big_shoulders)
    val digits = time.digits(clock.is24Hour)
    val hourBrush = Brush.verticalGradient(listOf(colors.main, colors.main), startY = 0f, endY = 1f)
    val minuteBrush = Brush.verticalGradient(listOf(colors.soft, colors.soft.copy(alpha = 0.82f)), 0f, 1f)

    BoxWithConstraints(modifier.fillMaxSize().background(Ink)) {
        val unit = min(maxWidth, maxHeight)
        val label = unit * 0.058f
        val inset = unit * 0.075f
        val event = EventColors(title = colors.soft, time = colors.main, mark = colors.main)
        if (maxWidth > maxHeight) {
            val colon = digits.indexOf(':')
            Column(
                Modifier.fillMaxSize().pixelShift().padding(horizontal = inset * 1.4f, vertical = inset),
                verticalArrangement = Arrangement.spacedBy(inset * 0.8f),
            ) {
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                    DateText(clock, label, colors.main)
                    StatusText(state, clock, label, colors.soft, Modifier.padding(start = inset), event)
                }
                RollingDigits(
                    text = digits,
                    glyphs = glyphs,
                    brush = { if (it < colon) hourBrush else minuteBrush },
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                )
            }
        } else {
            val (hours, minutes) = digits.split(":")
            Column(
                Modifier.fillMaxSize().pixelShift().padding(inset * 1.2f),
                verticalArrangement = Arrangement.spacedBy(inset * 0.8f, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                DateText(clock, label, colors.main)
                val half = Modifier.weight(1f, fill = false).fillMaxSize()
                RollingDigits(hours, glyphs, { hourBrush }, half, alignY = 1f)
                RollingDigits(minutes, glyphs, { minuteBrush }, half, alignY = 0f)
                StatusText(state, clock, label, colors.soft, event = event)
            }
        }
    }
}
