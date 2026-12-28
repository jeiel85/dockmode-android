package io.jeiel85.dockmode.standby.draw

import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em
import io.jeiel85.dockmode.ui.theme.Pretendard
import io.jeiel85.dockmode.util.ClockTime
import io.jeiel85.dockmode.util.Formatters
import java.util.Locale

/** Start of the current minute in epoch millis; changes once a minute. */
@Composable
fun StandbyClock.rememberMinute(): State<Long> = remember(this) { derivedStateOf { millis() / 60_000L * 60_000L } }

@Composable
fun StandbyClock.rememberMinuteTime(): State<ClockTime> =
    remember(this) { derivedStateOf { ClockTime.of(millis()).copy(second = 0) } }

/** Slow movement of the content that keeps bright pixels from burning in. Backgrounds do not move. */
val LocalPixelShift = compositionLocalOf<() -> IntOffset> { { IntOffset.Zero } }

@Composable
fun Modifier.pixelShift(): Modifier {
    val shift = LocalPixelShift.current
    return offset { shift() }
}

/** Screen readers cannot see drawn digits and hands, so whatever draws the time also says it. */
@Composable
fun Modifier.spokenTime(clock: StandbyClock): Modifier {
    val minute by clock.rememberMinute()
    val spoken = Formatters.formatTime(minute, currentLocale(), clock.is24Hour)
    return semantics { contentDescription = spoken }
}

/** Text that belongs to the drawing: its size follows the screen, not the system font size. */
@Composable
fun Dp.asTextSize(): TextUnit = with(LocalDensity.current) { this@asTextSize.toSp() }

@Composable
fun displayText(
    size: Dp,
    weight: FontWeight = FontWeight.SemiBold,
    family: FontFamily = Pretendard,
): TextStyle = TextStyle(
    fontFamily = family,
    fontWeight = weight,
    fontSize = size.asTextSize(),
    lineHeight = (size * 1.25f).asTextSize(),
    letterSpacing = (-0.01).em,
)

@Composable
fun currentLocale(): Locale = LocalConfiguration.current.locales.get(0) ?: Locale.getDefault()
