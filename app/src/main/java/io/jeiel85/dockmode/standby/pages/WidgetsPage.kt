package io.jeiel85.dockmode.standby.pages

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.pixelShift
import io.jeiel85.dockmode.standby.widgets.WidgetActions
import io.jeiel85.dockmode.standby.widgets.WidgetView
import io.jeiel85.dockmode.ui.theme.AccentColors
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Paper
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull

/** Two stacks of widgets next to each other (or above each other on an upright screen). */
@Composable
internal fun WidgetsPage(
    state: StandbyUiState,
    clock: StandbyClock,
    colors: AccentColors,
    actions: WidgetActions,
    onWidget: (WidgetSide, WidgetKind) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize().background(Ink)) {
        val gap = min(maxWidth, maxHeight) * 0.045f
        val stack: @Composable (WidgetSide, Modifier) -> Unit = { side, modifier ->
            WidgetStack(side, state, clock, colors, actions, { onWidget(side, it) }, modifier)
        }
        val frame = Modifier.fillMaxSize().pixelShift().padding(gap * 1.2f)
        if (maxWidth > maxHeight) {
            Row(frame, Arrangement.spacedBy(gap)) {
                stack(WidgetSide.Left, Modifier.weight(1f).fillMaxHeight())
                stack(WidgetSide.Right, Modifier.weight(1f).fillMaxHeight())
            }
        } else {
            Column(frame, Arrangement.spacedBy(gap)) {
                stack(WidgetSide.Left, Modifier.weight(1f).fillMaxWidth())
                stack(WidgetSide.Right, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun WidgetStack(
    side: WidgetSide,
    state: StandbyUiState,
    clock: StandbyClock,
    colors: AccentColors,
    actions: WidgetActions,
    onWidget: (WidgetKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val widgets = state.settings.widgets(side)
    val current by rememberUpdatedState(widgets)
    val report by rememberUpdatedState(onWidget)
    val first = widgets.indexOf(state.settings.currentWidget(side)).coerceAtLeast(0)
    val pager = rememberPagerState(first) { current.size }
    LaunchedEffect(pager) {
        snapshotFlow { current.getOrNull(pager.settledPage) }
            .filterNotNull()
            .distinctUntilChanged()
            .drop(1)
            .collect { report(it) }
    }
    Box(modifier.clipToBounds()) {
        VerticalPager(
            state = pager,
            modifier = Modifier.fillMaxSize(),
            pageSpacing = 12.dp,
            key = { current.getOrNull(it)?.name ?: it },
        ) { index ->
            val kind = widgets.getOrNull(index) ?: return@VerticalPager
            WidgetView(kind, clock, colors, state, actions, Modifier.pagerDepth(pager, index))
        }
        val dots by animateFloatAsState(
            targetValue = if (pager.isScrollInProgress && widgets.size > 1) 1f else 0f,
            animationSpec = if (pager.isScrollInProgress) tween(150) else tween(900, delayMillis = 500),
            label = "dots",
        )
        Column(
            Modifier.align(Alignment.CenterEnd).padding(end = 9.dp).graphicsLayer { alpha = dots },
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            widgets.indices.forEach { index ->
                val on = index == pager.currentPage
                val tone = Paper.copy(alpha = if (on) 0.95f else 0.35f)
                Box(Modifier.size(5.dp, if (on) 14.dp else 5.dp).clip(CircleShape).background(tone))
            }
        }
    }
}
