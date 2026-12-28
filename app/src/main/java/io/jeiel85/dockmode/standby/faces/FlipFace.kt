package io.jeiel85.dockmode.standby.faces

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.DigitGlyphs
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.currentLocale
import io.jeiel85.dockmode.standby.draw.displayText
import io.jeiel85.dockmode.standby.draw.drawDigits
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.util.Formatters

/** Split-flap clock. */
@Composable
fun FlipFace(clock: StandbyClock, colors: AccentColors, state: StandbyUiState, modifier: Modifier = Modifier) {
    val time by clock.rememberMinuteTime()
    val minute by clock.rememberMinute()
    val glyphs = rememberDigitGlyphs(R.font.big_shoulders)
    val (hours, minutes) = time.digits(clock.is24Hour).split(":")
    val period = if (clock.is24Hour) null else Formatters.formatPeriod(minute, currentLocale())

    BoxWithConstraints(modifier.fillMaxSize().background(Ink)) {
        val unit = min(maxWidth, maxHeight)
        val label = unit * 0.052f
        val gap = unit * 0.05f
        val landscape = maxWidth > maxHeight
        val upright = Modifier.size(maxWidth, maxWidth * 0.8f)
        Column(
            Modifier.fillMaxSize().pixelShift().padding(horizontal = unit * 0.1f, vertical = unit * 0.08f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.05f, Alignment.CenterVertically),
        ) {
            if (landscape) {
                Row(Modifier.weight(1f).fillMaxWidth(), Arrangement.spacedBy(gap)) {
                    FlipCard(hours, glyphs, colors, period, Modifier.weight(1f).fillMaxSize())
                    FlipCard(minutes, glyphs, colors, null, Modifier.weight(1f).fillMaxSize())
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth(), Arrangement.spacedBy(gap, Alignment.CenterVertically)) {
                    FlipCard(hours, glyphs, colors, period, Modifier.weight(1f, fill = false).then(upright))
                    FlipCard(minutes, glyphs, colors, null, Modifier.weight(1f, fill = false).then(upright))
                }
            }
            Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                DateText(clock, label, PaperDim)
                StatusText(state, clock, label, PaperDim, Modifier.padding(start = gap))
            }
        }
    }
}

private val FallEasing = CubicBezierEasing(0.55f, 0.05f, 0.45f, 1f)

@Composable
private fun FlipCard(
    text: String,
    glyphs: DigitGlyphs,
    colors: AccentColors,
    corner: String?,
    modifier: Modifier = Modifier,
) {
    var shown by remember { mutableStateOf(text) }
    var previous by remember { mutableStateOf(text) }
    val fall = remember { Animatable(1f) }
    LaunchedEffect(text) {
        if (text != shown) {
            previous = shown
            fall.snapTo(0f)
            shown = text
            fall.animateTo(1f, tween(640, easing = FallEasing))
        }
    }
    val falling = fall.value < 1f
    BoxWithConstraints(modifier) {
        val unit = min(maxWidth, maxHeight)
        // New value above the hinge, old value below it, and one flap falling between them.
        FlapHalf(shown, glyphs, colors, upper = true)
        FlapHalf(if (falling) previous else shown, glyphs, colors, upper = false)
        if (falling) {
            val upper = fall.value < 0.5f
            FlapHalf(
                text = if (upper) previous else shown,
                glyphs = glyphs,
                colors = colors,
                upper = upper,
                shade = { if (upper) fall.value else (1f - fall.value) * 0.6f },
                modifier = Modifier.graphicsLayer {
                    rotationX = if (upper) -180f * fall.value else 180f * (1f - fall.value)
                    cameraDistance = 14f * density
                },
            )
        }
        Hinge()
        if (corner != null) {
            Box(Modifier.padding(unit * 0.07f)) {
                Text(corner, style = displayText(unit * 0.075f, FontWeight.Bold), color = colors.soft)
            }
        }
    }
}

@Composable
private fun FlapHalf(
    text: String,
    glyphs: DigitGlyphs,
    colors: AccentColors,
    upper: Boolean,
    modifier: Modifier = Modifier,
    shade: () -> Float = { 0f },
) {
    val card = lerp(Color(0xFF1B1B1E), colors.deep, 0.35f)
    Canvas(modifier.fillMaxSize()) {
        val half = size.height / 2
        val area = if (upper) Rect(0f, 0f, size.width, half) else Rect(0f, half, size.width, size.height)
        clipRect(area.left, area.top, area.right, area.bottom) {
            val radius = CornerRadius(size.minDimension * 0.09f)
            val plate = if (upper) {
                Brush.verticalGradient(listOf(lerp(card, Color.White, 0.07f), card), 0f, half)
            } else {
                Brush.verticalGradient(
                    listOf(lerp(card, Color.Black, 0.30f), lerp(card, Color.Black, 0.08f)),
                    half,
                    size.height,
                )
            }
            drawRoundRect(plate, cornerRadius = radius)
            val height = minOf(size.height * 0.74f, size.width * 0.84f / (glyphs.cell * 2 + 0.08f))
            val fill = if (upper) colors.main else lerp(colors.main, Color.Black, 0.07f)
            drawDigits(text, glyphs, Offset(size.width / 2, half), height, SolidColor(fill))
            drawRoundRect(Color.Black.copy(alpha = shade().coerceIn(0f, 1f)), cornerRadius = radius)
        }
    }
}

@Composable
private fun Hinge() {
    Canvas(Modifier.fillMaxSize()) {
        val line = size.height * 0.011f
        drawRect(Color.Black, Offset(0f, size.height / 2 - line / 2), Size(size.width, line))
        drawPin(0f)
        drawPin(size.width)
    }
}

private fun DrawScope.drawPin(x: Float) {
    val pin = Size(size.minDimension * 0.045f, size.minDimension * 0.12f)
    drawRoundRect(
        Color.Black,
        Offset(x - pin.width / 2, size.height / 2 - pin.height / 2),
        pin,
        CornerRadius(pin.width * 0.4f),
    )
}
