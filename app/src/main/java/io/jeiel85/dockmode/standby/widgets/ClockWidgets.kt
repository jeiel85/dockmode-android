package io.jeiel85.dockmode.standby.widgets

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.draw.RollingDigits
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.drawMoon
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.standby.draw.spokenTime
import io.jeiel85.dockmode.standby.faces.AnalogDial
import io.jeiel85.dockmode.standby.faces.DialColors
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Outfit
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.PaperFaint
import io.jeiel85.dockmode.util.ClockTime
import io.jeiel85.dockmode.util.Formatters
import io.jeiel85.dockmode.util.MoonPhase
import io.jeiel85.dockmode.util.WorldCities
import kotlin.math.roundToInt

@Composable
internal fun AnalogWidget(clock: StandbyClock, colors: AccentColors, night: Boolean, unit: Dp) {
    val dial = remember(colors, night) { if (night) nightDial() else dayDial(colors) }
    AnalogDial(clock, dial, Modifier.size(unit * 0.88f).spokenTime(clock))
}

/** A white dial would light up a dark bedroom, so at night only the marks and the hands are bright. */
private fun nightDial() = DialColors(
    faceCenter = Color(0xFF1C1C1F),
    faceEdge = Color(0xFF0C0C0E),
    rim = Color.White.copy(alpha = 0.25f),
    mark = Paper,
    markDim = Paper.copy(alpha = 0.4f),
    hand = Paper,
    second = PaperDim,
)

private fun dayDial(colors: AccentColors) = DialColors(
    faceCenter = Color(0xFFFBF9F5),
    faceEdge = Color(0xFFE9E5DD),
    rim = Color.White,
    mark = Color(0xFF19191C),
    markDim = Color(0xFF19191C).copy(alpha = 0.35f),
    hand = Color(0xFF19191C),
    second = if (colors.main.isNearWhite()) Color(0xFFE8452C) else colors.main,
)

private fun Color.isNearWhite() = red > 0.85f && green > 0.85f && blue > 0.8f

/** Digits framed by a line that travels once around the card every minute. */
@Composable
internal fun DigitalWidget(clock: StandbyClock, colors: AccentColors, unit: Dp) {
    val time by clock.rememberMinuteTime()
    val minute by clock.rememberMinute()
    val second by remember(clock) { derivedStateOf { ClockTime.of(clock.millis()).second } }
    val trace by animateFloatAsState(
        targetValue = second / 60f,
        animationSpec = if (second == 0) snap() else tween(900, easing = LinearEasing),
        label = "second",
    )
    val glyphs = rememberDigitGlyphs(R.font.outfit_bold)
    val locale = currentLocale()
    Canvas(Modifier.fillMaxSize().padding(unit * 0.045f)) {
        val width = unit.toPx() * 0.014f
        val radius = CornerRadius(unit.toPx() * 0.082f)
        val track = Path().apply {
            // Starts at the top centre and runs clockwise.
            val box = Rect(Offset.Zero, size)
            val r = radius.x * 2
            moveTo(box.center.x, 0f)
            arcTo(Rect(box.right - r, 0f, box.right, r), -90f, 90f, false)
            arcTo(Rect(box.right - r, box.bottom - r, box.right, box.bottom), 0f, 90f, false)
            arcTo(Rect(0f, box.bottom - r, r, box.bottom), 90f, 90f, false)
            arcTo(Rect(0f, 0f, r, r), 180f, 90f, false)
            close()
        }
        drawPath(track, Color.White.copy(alpha = 0.07f), style = Stroke(width))
        val measure = PathMeasure().apply { setPath(track, false) }
        val lit = Path()
        measure.getSegment(0f, measure.length * trace, lit, true)
        drawPath(lit, colors.main, style = Stroke(width, cap = StrokeCap.Round))
    }
    Column(
        Modifier.fillMaxSize().padding(unit * 0.13f),
        verticalArrangement = Arrangement.spacedBy(unit * 0.065f, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            if (clock.is24Hour) Formatters.formatWeekday(minute, locale) else Formatters.formatPeriod(minute, locale),
            style = displayText(unit * 0.082f),
            color = colors.main,
        )
        RollingDigits(
            text = time.digits(clock.is24Hour),
            glyphs = glyphs,
            brush = { SolidColor(Paper) },
            tracking = 0.09f,
            modifier = Modifier.fillMaxWidth().height(unit * 0.32f).spokenTime(clock),
        )
        Text(Formatters.formatMonthDay(minute, locale), style = displayText(unit * 0.075f), color = PaperDim)
    }
}

@Composable
internal fun MoonWidget(clock: StandbyClock, colors: AccentColors, unit: Dp) {
    val minute by clock.rememberMinute()
    val phase = remember(minute / 3_600_000L) { MoonPhase.at(minute) }
    val surface = ImageBitmap.imageResource(R.drawable.moon)
    Column(
        Modifier.fillMaxSize().padding(unit * 0.07f),
        verticalArrangement = Arrangement.spacedBy(unit * 0.05f, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Canvas(Modifier.size(unit * 0.6f)) { drawMoon(surface, center, size.minDimension / 2, phase) }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(unit * 0.03f),
        ) {
            Text(stringResource(phase.name.titleRes()), style = displayText(unit * 0.078f), color = Paper)
            Text(
                "${(phase.illumination * 100).roundToInt()}%",
                style = displayText(unit * 0.078f),
                color = colors.main,
            )
        }
    }
}

private fun MoonPhase.Name.titleRes(): Int = when (this) {
    MoonPhase.Name.New -> R.string.moon_new
    MoonPhase.Name.WaxingCrescent -> R.string.moon_waxing_crescent
    MoonPhase.Name.FirstQuarter -> R.string.moon_first_quarter
    MoonPhase.Name.WaxingGibbous -> R.string.moon_waxing_gibbous
    MoonPhase.Name.Full -> R.string.moon_full
    MoonPhase.Name.WaningGibbous -> R.string.moon_waning_gibbous
    MoonPhase.Name.LastQuarter -> R.string.moon_last_quarter
    MoonPhase.Name.WaningCrescent -> R.string.moon_waning_crescent
}

@Composable
internal fun WorldWidget(clock: StandbyClock, colors: AccentColors, unit: Dp) {
    val minute by clock.rememberMinute()
    val cities = remember(minute) { WorldCities.at(minute) }
    Column(
        Modifier.fillMaxSize().padding(horizontal = unit * 0.1f, vertical = unit * 0.08f),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        cities.forEach { city ->
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                Column {
                    Text(stringResource(city.nameRes), style = displayText(unit * 0.078f), color = Paper, maxLines = 1)
                    Text(
                        offsetText(city),
                        style = displayText(unit * 0.052f, FontWeight.Medium),
                        color = PaperDim,
                        maxLines = 1,
                    )
                }
                Box(contentAlignment = Alignment.CenterEnd) {
                    Text(
                        city.time.digits(clock.is24Hour),
                        style = displayText(unit * 0.16f, FontWeight.Normal, Outfit),
                        color = if (city.time.hour in 7..18) colors.main else MoonTone,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun offsetText(city: WorldCities.CityTime): String {
    val day = stringResource(
        when {
            city.dayOffset < 0 -> R.string.world_yesterday
            city.dayOffset > 0 -> R.string.world_tomorrow
            else -> R.string.world_today
        },
    )
    val hours = city.offsetMinutes / 60f
    val number = if (hours % 1f == 0f) hours.toInt().toString() else hours.toString()
    val signed = if (hours > 0) "+$number" else number
    return stringResource(R.string.world_offset, day, signed)
}

private val MoonTone = Color(0.55f, 0.55f, 0.6f, PaperFaint.alpha)
