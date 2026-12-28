package io.jeiel85.dockmode.standby.widgets

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.ChargingState
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.boltPath
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Danger
import io.jeiel85.dockmode.ui.theme.Good
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Outfit
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.PaperFaint
import io.jeiel85.dockmode.util.CalendarPanelState
import io.jeiel85.dockmode.util.ClockTime
import io.jeiel85.dockmode.util.Formatters
import io.jeiel85.dockmode.util.MonthGrid
import io.jeiel85.dockmode.util.keepWords
import java.text.DateFormatSymbols
import java.util.Calendar

@Composable
internal fun MonthWidget(clock: StandbyClock, colors: AccentColors, unit: Dp) {
    val minute by clock.rememberMinute()
    val locale = currentLocale()
    val grid = remember(minute, locale) { MonthGrid.of(minute, Calendar.getInstance(locale).firstDayOfWeek) }
    val names = remember(locale) { DateFormatSymbols.getInstance(locale).shortWeekdays }
    val cell = unit * 0.122f
    val text = displayText(unit * 0.062f, FontWeight.SemiBold)
    Column(
        Modifier.width(cell * 7),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            Formatters.formatMonth(minute, locale),
            style = displayText(unit * 0.088f, FontWeight.Bold),
            color = colors.main,
            modifier = Modifier.padding(start = unit * 0.03f, bottom = unit * 0.02f),
        )
        Row {
            grid.weekdays.forEach { day ->
                CalendarCell(cell, unit * 0.08f) {
                    Text(names[day].take(1), style = displayText(unit * 0.046f), color = PaperFaint, maxLines = 1)
                }
            }
        }
        grid.weeks.forEach { week ->
            Row {
                week.forEachIndexed { column, day ->
                    val isToday = day == grid.today
                    CalendarCell(cell, if (grid.weeks.size > 5) unit * 0.103f else unit * 0.118f) {
                        if (isToday) Box(Modifier.size(unit * 0.108f).clip(CircleShape).background(colors.main))
                        if (day != null) {
                            Text(
                                day.toString(),
                                style = text,
                                color = when {
                                    isToday -> Ink
                                    grid.weekdays[column] == Calendar.SUNDAY -> Danger
                                    grid.weekdays[column] == Calendar.SATURDAY -> PaperDim
                                    else -> Paper
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarCell(width: Dp, height: Dp, content: @Composable () -> Unit) {
    Box(Modifier.size(width, height), contentAlignment = Alignment.Center) { content() }
}

@Composable
internal fun AgendaWidget(
    clock: StandbyClock,
    colors: AccentColors,
    state: StandbyUiState,
    actions: WidgetActions,
    unit: Dp,
) {
    val minute by clock.rememberMinute()
    val locale = currentLocale()
    Column(Modifier.fillMaxSize().padding(unit * 0.095f)) {
        Text(
            Formatters.formatWeekday(minute, locale),
            style = displayText(unit * 0.068f),
            color = colors.main,
            maxLines = 1,
        )
        Text(
            Formatters.formatMonthDay(minute, locale),
            style = displayText(unit * 0.135f, FontWeight.Bold),
            color = Paper,
            maxLines = 1,
        )
        Column(
            Modifier.weight(1f).fillMaxWidth().padding(top = unit * 0.05f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.04f),
        ) {
            when (state.calendar) {
                CalendarPanelState.Events -> state.events.take(3).forEach { EventRow(it, clock, colors, unit) }
                CalendarPanelState.Empty -> AgendaNote(R.string.standby_no_events, unit)
                CalendarPanelState.LoadFailed -> AgendaNote(R.string.standby_calendar_load_error, unit)
                CalendarPanelState.PermissionRequired -> {
                    val request = actions.onRequestCalendar
                    if (request == null) {
                        AgendaNote(R.string.standby_calendar_open_app, unit)
                    } else {
                        AgendaNote(R.string.standby_calendar_permission_required, unit)
                        Text(
                            stringResource(R.string.action_connect_calendar),
                            style = displayText(unit * 0.062f, FontWeight.Bold),
                            color = Ink,
                            modifier = Modifier
                                .padding(top = unit * 0.02f)
                                .clip(RoundedCornerShape(percent = 50))
                                .background(colors.main)
                                .clickable(onClick = request)
                                .padding(horizontal = unit * 0.07f, vertical = unit * 0.035f),
                        )
                    }
                }
                CalendarPanelState.Loading -> Unit
            }
        }
    }
}

@Composable
private fun AgendaNote(text: Int, unit: Dp) {
    Text(
        stringResource(text).keepWords(),
        style = displayText(unit * 0.062f, FontWeight.Medium),
        color = PaperDim,
    )
}

@Composable
private fun EventRow(event: CalendarEventSummary, clock: StandbyClock, colors: AccentColors, unit: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(unit * 0.04f)) {
        Box(Modifier.size(unit * 0.017f, unit * 0.115f).clip(CircleShape).background(colors.main))
        Column {
            Text(
                event.title.ifBlank { stringResource(R.string.event_untitled) },
                style = displayText(unit * 0.063f),
                color = Paper,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                if (event.allDay) {
                    stringResource(R.string.standby_all_day_event)
                } else {
                    Formatters.formatEventTimeRange(
                        event.startsAtMillis,
                        event.endsAtMillis,
                        allDay = false,
                        locale = currentLocale(),
                        is24Hour = clock.is24Hour,
                    )
                },
                style = displayText(unit * 0.05f, FontWeight.Medium),
                color = PaperDim,
                maxLines = 1,
            )
        }
    }
}

@Composable
internal fun BatteryWidget(clock: StandbyClock, battery: BatteryStatus, unit: Dp) {
    val level = battery.levelPercent
    val charging = battery.chargingState == ChargingState.Charging
    val color = when {
        battery.chargingState == ChargingState.Discharging && (level ?: 100) <= 20 -> Danger
        battery.chargingState == ChargingState.Discharging -> Paper
        else -> Good
    }
    val sweep by animateFloatAsState((level ?: 0) / 100f, tween(1200), label = "level")
    val minute by clock.rememberMinute()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(unit * 0.05f),
    ) {
        Box(Modifier.size(unit * 0.64f), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val width = size.minDimension * 0.095f
                val inset = Offset(width / 2, width / 2)
                val arc = Size(size.width - width, size.height - width)
                drawArc(color.copy(alpha = 0.14f), 0f, 360f, false, inset, arc, style = Stroke(width))
                rotate(-90f) {
                    val start = lerp(color, Color.Black, 0.35f)
                    val end = sweep.coerceIn(0.01f, 0.96f)
                    // The round cap sticks out before 0, so the last part of the circle has the starting colour.
                    val brush = Brush.sweepGradient(0f to start, end to color, 0.97f to color, 0.971f to start)
                    drawArc(brush, 0f, 360f * sweep, false, inset, arc, style = Stroke(width, cap = StrokeCap.Round))
                }
                if (charging) {
                    drawPath(boltPath(Offset(size.width / 2, size.height * 0.255f), size.height * 0.13f), color)
                }
            }
            Row(Modifier.padding(top = unit * 0.05f), verticalAlignment = Alignment.Bottom) {
                Text(
                    level?.toString() ?: "–",
                    style = displayText(unit * 0.23f, FontWeight.Bold, Outfit),
                    color = Paper,
                    maxLines = 1,
                )
                Text(
                    "%",
                    style = displayText(unit * 0.09f, FontWeight.Bold, Outfit),
                    color = PaperDim,
                    modifier = Modifier.padding(bottom = unit * 0.035f),
                )
            }
        }
        Text(
            batteryText(battery, minute, clock.is24Hour),
            style = displayText(unit * 0.062f),
            color = PaperDim,
            maxLines = 1,
        )
    }
}

@Composable
private fun batteryText(battery: BatteryStatus, nowMillis: Long, is24Hour: Boolean): String {
    val toFull = battery.millisToFull
    return when {
        battery.chargingState == ChargingState.Full -> stringResource(R.string.standby_full)
        battery.chargingState == ChargingState.Charging && toFull != null -> stringResource(
            R.string.battery_full_at,
            Formatters.formatTime(nowMillis + toFull, currentLocale(), is24Hour),
        )
        battery.chargingState == ChargingState.Charging -> stringResource(R.string.standby_charging)
        battery.chargingState == ChargingState.Discharging -> stringResource(R.string.standby_discharging)
        else -> stringResource(R.string.standby_unknown)
    }
}

@Composable
internal fun AlarmWidget(clock: StandbyClock, colors: AccentColors, alarmMillis: Long?, unit: Dp) {
    val minute by clock.rememberMinute()
    val locale = currentLocale()
    Column(
        Modifier.fillMaxSize().padding(unit * 0.1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(unit * 0.045f, Alignment.CenterVertically),
    ) {
        Icon(
            Icons.Rounded.Alarm,
            null,
            Modifier.size(unit * 0.17f),
            tint = if (alarmMillis == null) PaperFaint else colors.main,
        )
        if (alarmMillis == null) {
            Text(
                stringResource(R.string.alarm_none),
                style = displayText(unit * 0.075f),
                color = PaperDim,
                textAlign = TextAlign.Center,
            )
            return@Column
        }
        if (!clock.is24Hour) {
            Text(Formatters.formatPeriod(alarmMillis, locale), style = displayText(unit * 0.07f), color = PaperDim)
        }
        Text(
            ClockTime.of(alarmMillis).digits(clock.is24Hour),
            style = displayText(unit * 0.27f, FontWeight.Bold, Outfit),
            color = Paper,
            maxLines = 1,
        )
        Text(
            remainingText(alarmMillis - minute),
            style = displayText(unit * 0.066f),
            color = PaperDim,
            maxLines = 1,
            modifier = Modifier.height(unit * 0.09f),
        )
    }
}

@Composable
private fun remainingText(millis: Long): String {
    val minutes = (millis / 60_000L).coerceAtLeast(0L).toInt()
    val days = minutes / (24 * 60)
    val hours = minutes / 60 % 24
    return when {
        days > 0 -> stringResource(R.string.alarm_in_days, days, hours)
        hours > 0 -> stringResource(R.string.alarm_in_hours, hours, minutes % 60)
        else -> stringResource(R.string.alarm_in_minutes, minutes)
    }
}
