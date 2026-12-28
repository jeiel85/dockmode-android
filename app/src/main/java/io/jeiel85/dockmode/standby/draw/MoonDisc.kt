package io.jeiel85.dockmode.standby.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import io.jeiel85.dockmode.util.MoonPhase
import kotlin.math.abs
import kotlin.math.cos

private class Spot(val x: Float, val y: Float, val r: Float, val a: Float)

// Rough places of the large maria as seen from the northern hemisphere, in moon radii.
private val Maria = listOf(
    Spot(-0.33f, -0.38f, 0.34f, 0.30f),
    Spot(0.20f, -0.36f, 0.22f, 0.30f),
    Spot(0.38f, -0.12f, 0.25f, 0.32f),
    Spot(-0.60f, 0.02f, 0.34f, 0.26f),
    Spot(-0.18f, 0.36f, 0.22f, 0.24f),
    Spot(-0.44f, 0.34f, 0.16f, 0.26f),
    Spot(0.66f, 0.02f, 0.15f, 0.26f),
    Spot(0.70f, -0.32f, 0.11f, 0.32f),
    Spot(0.00f, -0.70f, 0.20f, 0.14f),
)
private val Craters = listOf(
    Spot(-0.10f, 0.74f, 0.07f, 0.55f),
    Spot(-0.30f, -0.06f, 0.05f, 0.55f),
    Spot(-0.58f, -0.20f, 0.035f, 0.5f),
    Spot(0.30f, 0.55f, 0.045f, 0.35f),
    Spot(0.12f, 0.22f, 0.04f, 0.3f),
)

fun DrawScope.drawMoon(center: Offset, radius: Float, phase: MoonPhase, light: Color = Color(0xFFF3EEDF)) {
    val disc = Path().apply { addOval(Rect(center, radius)) }
    drawPath(disc, Color(0xFF17181D))
    clipPath(disc) {
        drawSurface(center, radius, Color(0xFF26272D), 0.35f)
        clipPath(litPath(center, radius, phase)) {
            drawSurface(center, radius, light, 1f)
        }
    }
}

private fun DrawScope.drawSurface(c: Offset, r: Float, light: Color, contrast: Float) {
    drawCircle(
        Brush.radialGradient(
            0f to light,
            0.72f to light,
            1f to Color(light.red * 0.74f, light.green * 0.73f, light.blue * 0.72f),
            center = c + Offset(-r * 0.08f, -r * 0.1f),
            radius = r * 1.08f,
        ),
        r,
        c,
    )
    Maria.forEach { spot ->
        val at = c + Offset(spot.x * r, spot.y * r)
        val dark = Color(0xFF6A6763).copy(alpha = spot.a * 2.1f * contrast)
        drawCircle(
            Brush.radialGradient(
                0f to dark,
                0.55f to dark,
                1f to dark.copy(alpha = 0f),
                center = at,
                radius = spot.r * r * 1.25f,
            ),
            spot.r * r * 1.25f,
            at,
        )
    }
    Craters.forEach { spot ->
        val at = c + Offset(spot.x * r, spot.y * r)
        val glow = Color.White.copy(alpha = spot.a * contrast)
        val spread = spot.r * r * 1.8f
        drawCircle(Brush.radialGradient(listOf(glow, glow.copy(alpha = 0f)), at, spread), spread, at)
    }
}

/** The lit part: half a disc on the sunny side, bounded by the half ellipse of the terminator. */
private fun litPath(c: Offset, r: Float, phase: MoonPhase): Path {
    val outer = Rect(c, r)
    val bulge = cos(Math.toRadians(phase.elongation)).toFloat()
    val inner = Rect(c.x - r * abs(bulge), c.y - r, c.x + r * abs(bulge), c.y + r)
    val side = if (phase.isWaxing) 1f else -1f
    return Path().apply {
        arcTo(outer, -90f, 180f * side, forceMoveTo = true)
        arcTo(inner, 90f, if (bulge > 0f) -180f * side else 180f * side, forceMoveTo = false)
        close()
    }
}
