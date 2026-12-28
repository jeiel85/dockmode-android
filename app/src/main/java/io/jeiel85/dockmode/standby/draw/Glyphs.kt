package io.jeiel85.dockmode.standby.draw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp

@Composable
fun BatteryGlyph(level: Int, charging: Boolean, color: Color, height: Dp, modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .size(height * 2.05f, height)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
    ) {
        val stroke = size.height * 0.1f
        val body = Size(size.width * 0.9f, size.height)
        drawRoundRect(
            color.copy(alpha = color.alpha * 0.5f),
            Offset(stroke / 2, stroke / 2),
            Size(body.width - stroke, body.height - stroke),
            CornerRadius(size.height * 0.3f),
            Stroke(stroke),
        )
        drawRoundRect(
            color.copy(alpha = color.alpha * 0.5f),
            Offset(body.width + stroke * 0.5f, size.height * 0.33f),
            Size(size.width * 0.06f, size.height * 0.34f),
            CornerRadius(stroke),
        )
        val inset = stroke * 2
        drawRoundRect(
            color,
            Offset(inset, inset),
            Size((body.width - inset * 2) * (level / 100f).coerceIn(0.06f, 1f), body.height - inset * 2),
            CornerRadius(size.height * 0.16f),
        )
        if (charging) {
            val bolt = boltPath(Offset(body.width / 2, body.height / 2), size.height * 1.02f)
            drawPath(bolt, Color.Black, style = Stroke(stroke * 1.6f), blendMode = BlendMode.Clear)
            drawPath(bolt, color)
        }
    }
}

fun boltPath(center: Offset, height: Float): Path {
    val w = height * 0.62f
    val left = center.x - w / 2
    val top = center.y - height / 2
    return Path().apply {
        moveTo(left + w * 0.62f, top)
        lineTo(left, top + height * 0.57f)
        lineTo(left + w * 0.44f, top + height * 0.57f)
        lineTo(left + w * 0.36f, top + height)
        lineTo(left + w, top + height * 0.41f)
        lineTo(left + w * 0.55f, top + height * 0.41f)
        close()
    }
}

/** A capsule from [from] to [to] with round ends. */
fun DrawScope.drawCapsule(color: Color, from: Offset, to: Offset, width: Float) {
    drawLine(color, from, to, width, StrokeCap.Round)
}
