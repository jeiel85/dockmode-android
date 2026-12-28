package io.jeiel85.dockmode.standby.widgets

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Panel

/** What a widget can ask the host for. Null when the host cannot do it (screen saver). */
class WidgetActions(val onRequestCalendar: (() -> Unit)? = null)

@Composable
fun WidgetView(
    kind: WidgetKind,
    clock: StandbyClock,
    colors: AccentColors,
    state: StandbyUiState,
    actions: WidgetActions,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        val unit = min(maxWidth, maxHeight)
        Box(
            Modifier.fillMaxSize().clip(RoundedCornerShape(unit * 0.12f)).background(Panel),
            contentAlignment = Alignment.Center,
        ) {
            WidgetContent(kind, clock, colors, state, actions, unit)
        }
    }
}

@Composable
private fun WidgetContent(
    kind: WidgetKind,
    clock: StandbyClock,
    colors: AccentColors,
    state: StandbyUiState,
    actions: WidgetActions,
    unit: Dp,
) {
    when (kind) {
        WidgetKind.Analog -> AnalogWidget(clock, colors, unit)
        WidgetKind.Digital -> DigitalWidget(clock, colors, unit)
        WidgetKind.Moon -> MoonWidget(clock, colors, unit)
        WidgetKind.World -> WorldWidget(clock, colors, unit)
        WidgetKind.Month -> MonthWidget(clock, colors, unit)
        WidgetKind.Agenda -> AgendaWidget(clock, colors, state, actions, unit)
        WidgetKind.Battery -> BatteryWidget(clock, state.battery, unit)
        WidgetKind.Alarm -> AlarmWidget(clock, colors, state.nextAlarmMillis, unit)
    }
}

@StringRes
fun WidgetKind.titleRes(): Int = when (this) {
    WidgetKind.Analog -> R.string.widget_analog
    WidgetKind.Digital -> R.string.widget_digital
    WidgetKind.Moon -> R.string.widget_moon
    WidgetKind.World -> R.string.widget_world
    WidgetKind.Month -> R.string.widget_month
    WidgetKind.Agenda -> R.string.widget_agenda
    WidgetKind.Battery -> R.string.widget_battery
    WidgetKind.Alarm -> R.string.widget_alarm
}
