package io.jeiel85.dockmode.standby.faces

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.util.Formatters

/** A watch dial with the date beside it. */
@Composable
fun DialFace(clock: StandbyClock, colors: AccentColors, state: StandbyUiState, modifier: Modifier = Modifier) {
    val dial = remember(colors) {
        DialColors(
            faceCenter = lerp(colors.deep, Color.Black, 0.05f),
            faceEdge = lerp(colors.deep, Color.Black, 0.62f),
            rim = colors.soft.copy(alpha = 0.5f),
            mark = Paper,
            markDim = colors.soft.copy(alpha = 0.45f),
            hand = Paper,
            second = colors.main,
        )
    }
    BoxWithConstraints(
        modifier.fillMaxSize().background(Ink).background(
            Brush.linearGradient(listOf(Color.Transparent, colors.deep.copy(alpha = 0.55f))),
        ),
        contentAlignment = Alignment.Center,
    ) {
        val unit = min(maxWidth, maxHeight)
        val landscape = maxWidth > maxHeight
        // Squarer screens get a smaller dial so that the date still fits beside it.
        val dialSize = min(unit * 0.86f, maxWidth * 0.46f)
        if (landscape) {
            Row(
                Modifier.fillMaxSize().pixelShift().padding(horizontal = unit * 0.12f),
                horizontalArrangement = Arrangement.spacedBy(unit * 0.12f, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AnalogDial(clock, dial, Modifier.size(dialSize))
                DialDate(clock, colors, state, unit, Alignment.Start, Modifier.weight(1f, fill = false))
            }
        } else {
            Column(
                Modifier.fillMaxSize().pixelShift(),
                verticalArrangement = Arrangement.spacedBy(unit * 0.12f, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AnalogDial(clock, dial, Modifier.size(unit * 0.88f))
                val margin = Modifier.padding(horizontal = unit * 0.1f)
                DialDate(clock, colors, state, unit, Alignment.CenterHorizontally, margin)
            }
        }
    }
}

@Composable
private fun DialDate(
    clock: StandbyClock,
    colors: AccentColors,
    state: StandbyUiState,
    unit: Dp,
    align: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    val minute by clock.rememberMinute()
    val locale = currentLocale()
    BoxWithConstraints(modifier) {
        val date = Formatters.formatMonthDay(minute, locale)
        val dateSize = min(unit * 0.15f, maxWidth / date.length / 0.62f)
        Column(horizontalAlignment = align) {
            Text(
                Formatters.formatWeekday(minute, locale),
                style = displayText(unit * 0.075f),
                color = colors.main,
                maxLines = 1,
            )
            Text(
                date,
                style = displayText(dateSize, FontWeight.Bold),
                color = Paper,
                maxLines = 1,
            )
            val event = EventColors(title = Paper, time = PaperDim, mark = colors.main)
            StatusText(state, clock, unit * 0.058f, PaperDim, Modifier.padding(top = unit * 0.035f), event)
        }
    }
}
