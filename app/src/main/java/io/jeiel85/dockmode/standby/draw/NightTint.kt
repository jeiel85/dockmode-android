package io.jeiel85.dockmode.standby.draw

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.util.lerp

/**
 * Turns everything below it into shades of deep red as [amount] goes from 0 to 1.
 * Red light disturbs eyes that are used to the dark the least.
 */
fun Modifier.nightTint(amount: () -> Float): Modifier = drawWithContent {
    val t = amount()
    if (t <= 0f) {
        drawContent()
        return@drawWithContent
    }
    val paint = Paint().apply { colorFilter = ColorFilter.colorMatrix(nightMatrix(t)) }
    drawIntoCanvas { canvas ->
        canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
        drawContent()
        canvas.restore()
    }
}

private fun nightMatrix(t: Float): ColorMatrix {
    val luminance = floatArrayOf(0.30f, 0.55f, 0.15f)
    val gains = floatArrayOf(0.82f, 0.09f, 0.04f)
    val values = FloatArray(20)
    for (row in 0..2) {
        for (column in 0..2) {
            val identity = if (row == column) 1f else 0f
            values[row * 5 + column] = lerp(identity, luminance[column] * gains[row], t)
        }
    }
    values[18] = 1f
    return ColorMatrix(values)
}
