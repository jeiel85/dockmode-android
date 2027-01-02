package io.jeiel85.dockmode.standby.faces

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.RollingDigits
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.draw.rememberDigitGlyphs
import io.jeiel85.dockmode.standby.draw.rememberMinuteTime
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Paper

/** Quiet, high-contrast serif digits in the light of a bedside lamp. */
@Composable
fun SerifFace(clock: StandbyClock, colors: AccentColors, state: StandbyUiState, modifier: Modifier = Modifier) {
    val time by clock.rememberMinuteTime()
    val glyphs = rememberDigitGlyphs(R.font.gloock)
    val ink = SolidColor(lerp(Paper, colors.soft, 0.55f))
    val colonInk = SolidColor(colors.main)
    BoxWithConstraints(modifier.fillMaxSize().background(Color.Black).lampLight(colors)) {
        val unit = min(maxWidth, maxHeight)
        val landscape = maxWidth > maxHeight
        val digits = time.digits(clock.is24Hour)
        Column(
            Modifier.fillMaxSize().pixelShift().padding(horizontal = unit * 0.14f, vertical = unit * 0.1f),
            verticalArrangement = Arrangement.spacedBy(unit * 0.085f, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DateText(clock, unit * 0.058f, colors.soft)
            if (landscape) {
                RollingDigits(
                    text = digits,
                    glyphs = glyphs,
                    brush = { if (digits.getOrNull(it) == ':') colonInk else ink },
                    tracking = 0.05f,
                    modifier = Modifier.fillMaxWidth().height(unit * 0.5f),
                )
            } else {
                val line = Modifier.fillMaxWidth().height(unit * 0.52f)
                RollingDigits(digits.substringBefore(':'), glyphs, { ink }, line, tracking = 0.05f)
                RollingDigits(digits.substringAfter(':'), glyphs, { colonInk }, line, tracking = 0.05f)
            }
            val quiet = colors.soft.copy(alpha = 0.75f)
            StatusText(state, clock, unit * 0.052f, quiet, event = EventColors(colors.soft, quiet, colors.main))
        }
    }
}

private fun Modifier.lampLight(colors: AccentColors): Modifier = drawBehind {
    drawRect(
        Brush.radialGradient(
            0f to lerp(colors.deep, colors.main, 0.16f),
            0.45f to colors.deep,
            1f to Color.Black,
            center = Offset(size.width * 0.5f, size.height * 1.12f),
            radius = size.maxDimension * 0.78f,
        ),
    )
}
