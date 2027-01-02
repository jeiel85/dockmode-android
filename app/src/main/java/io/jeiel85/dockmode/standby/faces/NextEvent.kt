package io.jeiel85.dockmode.standby.faces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.util.Formatters
import io.jeiel85.dockmode.util.keepWords

/**
 * The next event of the day. Time and title share a line while both fit; otherwise the title, which is what
 * tells events apart, gets the full width and up to two lines, with the time under it as in the agenda widget.
 * Where a clock leaves room for one line only, the title is shortened rather than the time pushed off the screen.
 */
@Composable
internal fun NextEvent(
    event: CalendarEventSummary,
    clock: StandbyClock,
    size: Dp,
    colors: EventColors,
    modifier: Modifier = Modifier,
) {
    val time = Formatters.formatTime(event.startsAtMillis, currentLocale(), clock.is24Hour)
    val title = event.title.trim().ifEmpty { stringResource(R.string.event_untitled) }
    val style = displayText(size)
    val gap = size * 0.55f
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val oneLine = remember(time, title, style, density) {
        with(density) {
            measurer.measure(time, style).size.width.toDp() + gap + measurer.measure(title, style).size.width.toDp()
        }
    }
    BoxWithConstraints(modifier) {
        // Heights of the time under one and under two lines of the title.
        val titleLines = if (maxHeight >= size * 4.05f) 2 else 1
        if (oneLine <= maxWidth || maxHeight < size * 2.7f) {
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                Text(time, style = style, color = colors.time, maxLines = 1)
                Text(
                    title,
                    style = style,
                    color = colors.title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        } else {
            Column(
                Modifier.sideBar(colors.mark, size * 0.17f).padding(start = size * 0.75f),
                verticalArrangement = Arrangement.spacedBy(size * 0.1f),
            ) {
                Text(
                    title.keepWords(),
                    style = displayText(size * 1.1f),
                    color = colors.title,
                    maxLines = titleLines,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(time, style = displayText(size * 0.92f, FontWeight.Medium), color = colors.time, maxLines = 1)
            }
        }
    }
}

/** Colours of [NextEvent] on one face; [mark] is the bar beside the lines when there is more than one. */
internal class EventColors(val title: Color, val time: Color, val mark: Color)

private fun Modifier.sideBar(color: Color, width: Dp): Modifier = drawBehind {
    drawRoundRect(color, size = Size(width.toPx(), size.height), cornerRadius = CornerRadius(width.toPx() / 2))
}
