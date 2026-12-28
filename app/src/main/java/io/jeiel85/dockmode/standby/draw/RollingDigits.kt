package io.jeiel85.dockmode.standby.draw

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.util.lerp
import kotlin.math.min

private val RollEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/**
 * Digits drawn as large as the given space allows. Digits that change roll upwards; the others slide to
 * their new place.
 *
 * @param brush fill of the character at an index of [text]; its coordinates are in digit heights (0..1).
 * @param align horizontal position of the text in the free space, 0 = left, 0.5 = centre, 1 = right.
 */
@Composable
fun RollingDigits(
    text: String,
    glyphs: DigitGlyphs,
    brush: (Int) -> Brush,
    modifier: Modifier = Modifier,
    tracking: Float = 0.06f,
    align: Float = 0.5f,
    alignY: Float = 0.5f,
) {
    var shown by remember { mutableStateOf(text) }
    var previous by remember { mutableStateOf(text) }
    val progress = remember { Animatable(1f) }
    LaunchedEffect(text) {
        if (text != shown) {
            previous = shown
            progress.snapTo(0f)
            shown = text
            progress.animateTo(1f, tween(900, easing = RollEasing))
        }
    }
    Canvas(modifier) {
        val p = progress.value
        val old = glyphs.layout(previous, tracking)
        val new = glyphs.layout(shown, tracking)
        val total = lerp(old.last(), new.last(), p)
        val scale = min(size.width / total, size.height)
        val origin = Offset((size.width - total * scale) * align, (size.height - scale) * alignY)
        val comparable = previous.length == shown.length
        for (i in shown.indices) {
            val x = if (comparable) lerp(old[i], new[i], p) else new[i]
            val same = comparable && previous[i] == shown[i]
            val rise = if (same) 0f else (1f - p) * 0.4f
            drawGlyph(glyphs[shown[i]], origin, scale, x, rise, brush(i), if (same) 1f else p)
            if (!same && comparable && p < 1f) {
                drawGlyph(glyphs[previous[i]], origin, scale, x, -p * 0.4f, brush(i), 1f - p)
            }
        }
    }
}

private fun DrawScope.drawGlyph(
    glyph: DigitGlyphs.Glyph,
    origin: Offset,
    scale: Float,
    x: Float,
    y: Float,
    brush: Brush,
    alpha: Float,
) {
    withTransform({
        translate(origin.x + x * scale, origin.y + y * scale)
        scale(scale, scale, Offset.Zero)
    }) {
        drawPath(glyph.path, brush, alpha.coerceIn(0f, 1f))
    }
}

/** Draws [text] without animation, centred on [center] with digits [height] pixels high. */
fun DrawScope.drawDigits(
    text: String,
    glyphs: DigitGlyphs,
    center: Offset,
    height: Float,
    brush: Brush,
    tracking: Float = 0.08f,
) {
    val edges = glyphs.layout(text, tracking)
    val origin = Offset(center.x - edges.last() * height / 2, center.y - height / 2)
    text.forEachIndexed { i, char -> drawGlyph(glyphs[char], origin, height, edges[i], 0f, brush, 1f) }
}
