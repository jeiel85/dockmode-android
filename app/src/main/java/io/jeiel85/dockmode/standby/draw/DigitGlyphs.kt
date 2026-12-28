package io.jeiel85.dockmode.standby.draw

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.annotation.FontRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.res.ResourcesCompat

/**
 * Outlines of the clock digits, scaled so that a digit is exactly 1 high and starts at (0, 0).
 * Text layout leaves room for ascenders and line spacing; big clock digits need the ink itself to fill the screen.
 */
class DigitGlyphs(typeface: Typeface) {
    class Glyph(val path: Path, val width: Float)

    private val glyphs: Map<Char, Glyph>

    /** Width of the widest digit. */
    val cell: Float

    init {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = TEXT_SIZE
        }
        val outlines = CHARS.associateWith { char ->
            android.graphics.Path().also { paint.getTextPath(char.toString(), 0, 1, 0f, 0f, it) }
        }
        val bounds = outlines.mapValues { (_, path) -> RectF().also { path.computeBounds(it, true) } }
        val digits = bounds.filterKeys { it != ':' }.values
        val top = digits.minOf { it.top }
        val height = digits.maxOf { it.bottom } - top
        glyphs = outlines.mapValues { (char, path) ->
            val box = bounds.getValue(char)
            val matrix = android.graphics.Matrix().apply {
                setTranslate(-box.left, -top)
                postScale(1f / height, 1f / height)
            }
            path.transform(matrix)
            Glyph(path.asComposePath(), box.width() / height)
        }
        cell = digits.maxOf { it.width() } / height
    }

    operator fun get(char: Char): Glyph = glyphs.getValue(char)

    /** Left edge of every character plus the total width at the end. */
    fun layout(text: String, tracking: Float): FloatArray {
        val edges = FloatArray(text.length + 1)
        text.forEachIndexed { i, char ->
            edges[i + 1] = edges[i] + get(char).width + if (i < text.lastIndex) tracking else 0f
        }
        return edges
    }

    private companion object {
        const val TEXT_SIZE = 1_000f
        const val CHARS = "0123456789:"
    }
}

@Composable
fun rememberDigitGlyphs(@FontRes font: Int): DigitGlyphs {
    val context = LocalContext.current
    return remember(font) { DigitGlyphs(ResourcesCompat.getFont(context, font) ?: Typeface.DEFAULT_BOLD) }
}
