package io.jeiel85.dockmode.standby.pages

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.faces.ClockFaceView
import io.jeiel85.dockmode.ui.theme.AccentColors
import kotlin.math.absoluteValue

@Composable
internal fun ClockPage(faces: PagerState, state: StandbyUiState, clock: StandbyClock, colors: AccentColors) {
    VerticalPager(faces, Modifier.fillMaxSize().clipToBounds()) { index ->
        ClockFaceView(ClockFace.entries[index], clock, colors, state, Modifier.pagerDepth(faces, index))
    }
}

/** The page that leaves sinks back and fades a little, so the new one reads as lying on top. */
internal fun Modifier.pagerDepth(state: PagerState, index: Int): Modifier = graphicsLayer {
    val distance = ((state.currentPage - index) + state.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
    val scale = 1f - distance * 0.1f
    scaleX = scale
    scaleY = scale
    alpha = 1f - distance * 0.6f
}
