package io.jeiel85.dockmode.standby.draw

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import io.jeiel85.dockmode.util.MoonPhase
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt

/** [surface] is a full moon that fills the picture edge to edge. */
fun DrawScope.drawMoon(surface: ImageBitmap, center: Offset, radius: Float, phase: MoonPhase) {
    val topLeft = IntOffset((center.x - radius).roundToInt(), (center.y - radius).roundToInt())
    val side = IntSize((radius * 2).roundToInt(), (radius * 2).roundToInt())
    val disc = Path().apply { addOval(Rect(center, radius)) }
    clipPath(disc) {
        drawImage(
            surface,
            dstOffset = topLeft,
            dstSize = side,
            colorFilter = ColorFilter.tint(EarthShine, BlendMode.Modulate),
            // Added to what is behind it, so that the dark side never looks like a hole in the sky.
            blendMode = BlendMode.Plus,
            filterQuality = FilterQuality.High,
        )
        clipPath(litPath(center, radius, phase)) {
            drawImage(surface, dstOffset = topLeft, dstSize = side, filterQuality = FilterQuality.High)
        }
    }
}

private val EarthShine = Color(0xFF26272E)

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
