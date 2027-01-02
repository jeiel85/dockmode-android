package io.jeiel85.dockmode.standby.faces

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.ChargingState
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.BatteryGlyph
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.draw.spokenTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.util.Formatters

@Composable
fun ClockFaceView(
    face: ClockFace,
    clock: StandbyClock,
    colors: AccentColors,
    state: StandbyUiState,
    modifier: Modifier = Modifier,
) {
    // The words face says its own words.
    val spoken = if (face == ClockFace.Words) modifier else modifier.spokenTime(clock)
    when (face) {
        ClockFace.Bold -> BoldFace(clock, colors, state, spoken)
        ClockFace.Dial -> DialFace(clock, colors, state, spoken)
        ClockFace.Sky -> SkyFace(clock, state, spoken)
        ClockFace.Flip -> FlipFace(clock, colors, state, spoken)
        ClockFace.Serif -> SerifFace(clock, colors, state, spoken)
        ClockFace.Words -> WordsFace(clock, colors, state, modifier)
    }
}

@StringRes
fun ClockFace.titleRes(): Int = when (this) {
    ClockFace.Bold -> R.string.face_bold
    ClockFace.Dial -> R.string.face_dial
    ClockFace.Sky -> R.string.face_sky
    ClockFace.Flip -> R.string.face_flip
    ClockFace.Serif -> R.string.face_serif
    ClockFace.Words -> R.string.face_words
}

/** Whether the accent colour changes this face. The sky always shows its own colours. */
val ClockFace.usesAccent: Boolean get() = this != ClockFace.Sky

@Composable
internal fun DateText(clock: StandbyClock, size: Dp, color: Color, modifier: Modifier = Modifier) {
    val minute by clock.rememberMinute()
    Text(
        text = Formatters.formatDate(minute, currentLocale()),
        style = displayText(size),
        color = color,
        maxLines = 1,
        modifier = modifier,
    )
}

/**
 * The line under a clock: the date with the battery or the next event beside it. On an upright screen they
 * would squeeze each other, so there the event goes under the date.
 */
@Composable
internal fun FaceFooter(
    state: StandbyUiState,
    clock: StandbyClock,
    size: Dp,
    upright: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val event = EventColors(title = Paper, time = PaperDim, mark = accent)
    if (upright && state.nextEvent != null) {
        Column(modifier.fillMaxWidth(), Arrangement.spacedBy(size * 0.7f)) {
            DateText(clock, size, PaperDim)
            StatusText(state, clock, size, PaperDim, event = event)
        }
    } else {
        Row(modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            DateText(clock, size, PaperDim)
            StatusText(state, clock, size, PaperDim, Modifier.padding(start = size), event)
        }
    }
}

/** Battery level, or the next event when there is one today. */
@Composable
internal fun StatusText(
    state: StandbyUiState,
    clock: StandbyClock,
    size: Dp,
    color: Color,
    modifier: Modifier = Modifier,
    event: EventColors = EventColors(color, color, color),
) {
    val next = state.nextEvent
    if (next != null) return NextEvent(next, clock, size, event, modifier)
    val level = state.battery.levelPercent ?: return
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        BatteryGlyph(
            level = level,
            charging = state.battery.chargingState == ChargingState.Charging,
            color = color,
            height = size * 0.78f,
        )
        Spacer(Modifier.width(size * 0.4f))
        Text("$level%", style = displayText(size), color = color, maxLines = 1)
    }
}
