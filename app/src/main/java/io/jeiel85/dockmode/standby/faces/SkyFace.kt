package io.jeiel85.dockmode.standby.faces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.min
import androidx.compose.ui.util.lerp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.RollingDigits
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.drawMoon
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.util.MoonPhase
import io.jeiel85.dockmode.util.SkyModel
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/** A landscape whose light follows the time of day. */
@Composable
fun SkyFace(clock: StandbyClock, state: StandbyUiState, modifier: Modifier = Modifier) {
    val surface = ImageBitmap.imageResource(R.drawable.moon)
    val time by clock.rememberMinuteTime()
    val minute by clock.rememberMinute()
    val sky = remember(time) { SkyModel.at(time.minuteOfDay) }
    val moon = remember(minute / 3_600_000L) { MoonPhase.at(minute) }
    val glyphs = rememberDigitGlyphs(R.font.outfit)
    BoxWithConstraints(modifier.fillMaxSize().landscape(sky, moon, surface)) {
        val unit = min(maxWidth, maxHeight)
        val landscape = maxWidth > maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .pixelShift()
                .padding(horizontal = unit * 0.12f)
                .padding(top = unit * if (landscape) 0.13f else 0.32f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.05f),
            horizontalAlignment = Alignment.Start,
        ) {
            RollingDigits(
                text = time.digits(clock.is24Hour),
                glyphs = glyphs,
                brush = { SolidColor(Color.White) },
                tracking = 0.09f,
                align = 0f,
                modifier = Modifier.fillMaxWidth().height(unit * if (landscape) 0.29f else 0.27f),
            )
            DateText(clock, unit * 0.06f, Color.White)
            val quiet = Color.White.copy(alpha = 0.8f)
            StatusText(state, clock, unit * 0.05f, quiet, event = EventColors(Color.White, quiet, quiet))
        }
    }
}

private class Star(val x: Float, val y: Float, val size: Float, val alpha: Float)

private val Stars = Random(7).let { random ->
    List(170) {
        val y = random.nextFloat()
        Star(
            x = random.nextFloat(),
            y = y * 0.78f,
            size = 0.5f + random.nextFloat() * random.nextFloat() * 1.6f,
            alpha = (1f - y * 0.7f) * (0.35f + random.nextFloat() * 0.65f),
        )
    }
}

private fun Modifier.landscape(sky: SkyModel, moon: MoonPhase, surface: ImageBitmap): Modifier = drawWithCache {
    val top = Color(sky.top)
    val middle = Color(sky.middle)
    val horizon = Color(sky.horizon)
    val ground = size.height * 0.80f
    val air = Brush.verticalGradient(0f to top, 0.55f to middle, 1f to horizon, startY = 0f, endY = ground)
    val unit = size.minDimension
    // The body travels over the right part of the picture, clear of the digits on the left.
    val body = if (size.width > size.height) {
        val start = max(size.width * 0.56f, unit * 1.32f)
        Offset(lerp(start, size.width * 0.92f, sky.path), ground - unit * (0.02f + 0.56f * sky.altitude))
    } else {
        Offset(size.width * (0.14f + 0.72f * sky.path), ground - size.height * (0.02f + 0.20f * sky.altitude))
    }
    val ridges = List(4) { layer -> ridge(size, ground, layer) }
    val night = Color(0xFF04060D)
    onDrawBehind {
        drawRect(air)
        if (sky.stars > 0f) drawStars(sky.stars, unit)
        if (sky.isDay) {
            drawSun(body, unit, horizon, sky.altitude)
        } else {
            drawMoonlight(body, unit, moon, sky.altitude, surface)
        }
        ridges.forEachIndexed { layer, path ->
            val depth = (layer + 1) / ridges.size.toFloat()
            val tone = lerp(lerp(horizon, middle, 0.45f), night, 0.20f + 0.70f * depth)
            val fill = listOf(tone, lerp(tone, night, 0.45f))
            drawPath(path, Brush.verticalGradient(fill, ground - unit * 0.2f, size.height))
        }
    }
}

private fun DrawScope.drawStars(amount: Float, unit: Float) {
    Stars.forEach { star ->
        drawCircle(
            Color.White.copy(alpha = star.alpha * amount),
            star.size * unit * 0.0021f,
            Offset(star.x * size.width, star.y * size.height),
        )
    }
}

private fun DrawScope.drawSun(at: Offset, unit: Float, horizon: Color, altitude: Float) {
    val warm = lerp(horizon, Color(0xFFFFF6DC), 0.35f + 0.65f * altitude)
    drawGlow(warm, 0.55f, at, unit * 0.62f)
    drawGlow(warm, 0.8f, at, unit * 0.17f)
    drawCircle(lerp(warm, Color.White, 0.55f), unit * 0.066f, at)
}

private fun DrawScope.drawMoonlight(
    at: Offset,
    unit: Float,
    moon: MoonPhase,
    altitude: Float,
    surface: ImageBitmap,
) {
    val glow = Color(0xFFC9D6FF)
    val strength = (0.12f + 0.22f * moon.illumination.toFloat()) * (0.4f + 0.6f * altitude)
    drawGlow(glow, strength, at, unit * 0.42f)
    drawMoon(surface, at, unit * 0.075f, moon)
}

/** One hill line; farther layers are smoother and higher. */
private fun ridge(size: Size, ground: Float, layer: Int): Path {
    val unit = size.minDimension
    val base = ground - unit * (0.085f - layer * 0.062f)
    val amplitude = unit * (0.055f - layer * 0.006f)
    val phase = layer * 2.1f + 0.6f
    return Path().apply {
        moveTo(0f, size.height)
        val steps = 120
        for (i in 0..steps) {
            val x = size.width * i / steps
            val u = x / unit * 2f * PI.toFloat()
            val wave = sin(u * 0.36f + phase) * 0.6f +
                sin(u * 0.83f + phase * 1.7f) * 0.3f +
                sin(u * 1.9f + phase * 3.1f) * 0.1f
            lineTo(x, base - amplitude * wave)
        }
        lineTo(size.width, size.height)
        close()
    }
}

private val GlowSteps = listOf(1f, 0.66f, 0.36f, 0.15f, 0.04f, 0f)

private fun DrawScope.drawGlow(color: Color, strength: Float, at: Offset, radius: Float) {
    // Falls off quickly at first and then slowly, so that the rim of the circle cannot be seen.
    val fade = GlowSteps.map { color.copy(alpha = strength * it) }
    drawCircle(Brush.radialGradient(fade, at, radius), radius, at)
}
