package io.jeiel85.dockmode.standby.faces

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.draw.DigitGlyphs
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.drawCapsule
import io.jeiel85.dockmode.standby.draw.drawDigits
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.util.ClockTime
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Colours of a watch dial. */
class DialColors(
    val faceCenter: Color,
    val faceEdge: Color,
    val rim: Color,
    val mark: Color,
    val markDim: Color,
    val hand: Color,
    val second: Color,
)

@Composable
fun AnalogDial(clock: StandbyClock, colors: DialColors, modifier: Modifier = Modifier) {
    val glyphs = rememberDigitGlyphs(R.font.outfit_bold)
    val time by remember(clock) { derivedStateOf { ClockTime.of(clock.millis()) } }
    // The second hand jumps like a quartz watch. It counts on from 59 to 60 so that it never turns back.
    val second = remember { Animatable(ClockTime.of(clock.millis()).second.toFloat()) }
    LaunchedEffect(time.second) {
        val target = time.second.toFloat()
        val from = second.value % 60f
        second.snapTo(if (from > target + 30f) from - 60f else from)
        second.animateTo(target, spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMedium))
    }

    Canvas(modifier) {
        val r = size.minDimension / 2
        val c = Offset(size.width / 2, size.height / 2)
        drawDialPlate(c, r, colors)
        drawMarks(c, r, colors, glyphs)

        val minutes = time.minute + time.second / 60f
        val hours = time.hour % 12 + minutes / 60f
        val shadow = Offset(0f, r * 0.018f)
        drawHand(c + shadow, hours * 30f, r * 0.50f, r * 0.062f, Color.Black.copy(alpha = 0.28f))
        drawHand(c, hours * 30f, r * 0.50f, r * 0.062f, colors.hand)
        drawHand(c + shadow, minutes * 6f, r * 0.80f, r * 0.062f, Color.Black.copy(alpha = 0.28f))
        drawHand(c, minutes * 6f, r * 0.80f, r * 0.062f, colors.hand)

        val direction = direction(second.value * 6f)
        drawCapsule(colors.second, c - direction * (r * 0.17f), c + direction * (r * 0.87f), r * 0.017f)
        drawCircle(colors.second, r * 0.046f, c)
        drawCircle(colors.faceCenter, r * 0.018f, c)
    }
}

private fun DrawScope.drawDialPlate(c: Offset, r: Float, colors: DialColors) {
    drawCircle(Brush.radialGradient(listOf(colors.faceCenter, colors.faceEdge), c, r), r, c)
    drawCircle(
        Brush.verticalGradient(listOf(colors.rim, colors.rim.copy(alpha = colors.rim.alpha * 0.25f)), c.y - r, c.y + r),
        r - r * 0.006f,
        c,
        style = Stroke(r * 0.012f),
    )
}

private fun DrawScope.drawMarks(c: Offset, r: Float, colors: DialColors, glyphs: DigitGlyphs) {
    for (minute in 0 until 60) {
        val d = direction(minute * 6f)
        val quarter = minute % 15 == 0
        when {
            quarter -> drawCapsule(colors.mark, c + d * (r * 0.925f), c + d * (r * 0.905f), r * 0.022f)
            minute % 5 == 0 -> drawCapsule(colors.mark, c + d * (r * 0.915f), c + d * (r * 0.755f), r * 0.030f)
            else -> drawCapsule(colors.markDim, c + d * (r * 0.925f), c + d * (r * 0.895f), r * 0.009f)
        }
    }
    val height = r * 0.17f
    val brush = SolidColor(colors.mark)
    listOf("12" to 0f, "3" to 90f, "6" to 180f, "9" to 270f).forEach { (text, angle) ->
        drawDigits(text, glyphs, c + direction(angle) * (r * 0.765f), height, brush)
    }
}

/** A baton with a thin stem at the centre, so the dial stays visible around the pin. */
private fun DrawScope.drawHand(c: Offset, angle: Float, length: Float, width: Float, color: Color) {
    val d = direction(angle)
    drawCapsule(color, c, c + d * (length * 0.3f), width * 0.36f)
    drawCapsule(color, c + d * (length * 0.26f), c + d * (length - width / 2), width)
    drawCircle(color, width * 0.62f, c)
}

private fun direction(degrees: Float): Offset {
    val radians = degrees * PI.toFloat() / 180f
    return Offset(sin(radians), -cos(radians))
}
