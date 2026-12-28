package io.jeiel85.dockmode.standby.faces

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Outfit
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.util.WordClock

/** The time spelled out: a letter board in Korean, large words in other languages. */
@Composable
fun WordsFace(clock: StandbyClock, colors: AccentColors, state: StandbyUiState, modifier: Modifier = Modifier) {
    val time by clock.rememberMinuteTime()
    BoxWithConstraints(modifier.fillMaxSize().background(Ink)) {
        val unit = min(maxWidth, maxHeight)
        Column(
            Modifier.fillMaxSize().pixelShift().padding(horizontal = unit * 0.09f, vertical = unit * 0.08f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.05f),
        ) {
            if (currentLocale().language == "ko") {
                KoreanBoard(
                    clock,
                    WordClock.koreanCells(time.hour, time.minute),
                    colors,
                    Modifier.weight(1f).fillMaxWidth(),
                )
            } else {
                EnglishWords(WordClock.english(time.hour, time.minute), colors, Modifier.weight(1f).fillMaxWidth())
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                DateText(clock, unit * 0.052f, PaperDim)
                StatusText(state, clock, unit * 0.052f, PaperDim, Modifier.padding(start = unit * 0.05f))
            }
        }
    }
}

@Composable
private fun KoreanBoard(clock: StandbyClock, lit: List<Int>, colors: AccentColors, modifier: Modifier = Modifier) {
    val spoken = WordClock.koreanText(lit)
    BoxWithConstraints(
        modifier.clearAndSetSemantics { contentDescription = spoken },
        contentAlignment = Alignment.Center,
    ) {
        val rows = WordClock.KOREAN_BOARD
        val columns = rows.first().length
        val cellHeight = maxHeight / rows.size
        val cellWidth = min(maxWidth / columns, cellHeight * 1.7f)
        val letter = min(cellHeight * 0.68f, cellWidth * 0.72f)
        val rowHeight = min(cellHeight, letter * 1.9f)
        Column {
            rows.forEachIndexed { row, letters ->
                Row {
                    letters.forEachIndexed { column, char ->
                        val index = row * columns + column
                        Box(Modifier.size(cellWidth, rowHeight), contentAlignment = Alignment.Center) {
                            if (index == rows.size * columns - 1) {
                                SecondDot(clock, colors, letter * 0.26f)
                            } else {
                                BoardLetter(char, index in lit, colors, letter)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BoardLetter(char: Char, lit: Boolean, colors: AccentColors, size: Dp) {
    val color by animateColorAsState(
        targetValue = if (lit) colors.main else Paper.copy(alpha = 0.13f),
        animationSpec = tween(900),
        label = "letter",
    )
    Text(
        char.toString(),
        style = displayText(size, if (lit) FontWeight.ExtraBold else FontWeight.SemiBold),
        color = color,
    )
}

@Composable
private fun SecondDot(clock: StandbyClock, colors: AccentColors, size: Dp) {
    val on by remember(clock) { derivedStateOf { clock.millis() / 1_000 % 2 == 0L } }
    val alpha by animateFloatAsState(if (on) 1f else 0.2f, tween(500), label = "second")
    Box(Modifier.size(size).graphicsLayer { this.alpha = alpha }.clip(CircleShape).background(colors.soft))
}

@Composable
private fun EnglishWords(words: List<String>, colors: AccentColors, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterStart) {
        val longest = words.maxOf { it.length }
        val size = min(maxHeight / words.size / 1.12f, maxWidth / longest / 0.56f)
        Column(Modifier.clearAndSetSemantics { contentDescription = words.joinToString(" ") }) {
            words.forEachIndexed { index, word ->
                Text(
                    word,
                    style = displayText(size, FontWeight.Bold, Outfit).let {
                        it.copy(lineHeight = it.fontSize * 1.08f)
                    },
                    color = if (index == 0) colors.main else colors.soft,
                    maxLines = 1,
                )
            }
        }
    }
}
