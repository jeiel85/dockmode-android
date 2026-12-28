package io.jeiel85.dockmode.standby

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide
import io.jeiel85.dockmode.standby.draw.LocalPixelShift
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.draw.nightTint
import io.jeiel85.dockmode.standby.draw.rememberMinute
import io.jeiel85.dockmode.standby.pages.ClockPage
import io.jeiel85.dockmode.standby.pages.PhotosPage
import io.jeiel85.dockmode.standby.pages.WidgetsPage
import io.jeiel85.dockmode.standby.widgets.WidgetActions
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.colors
import io.jeiel85.dockmode.util.BurnInOffset
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** What the standby screen reports back. The nullable ones need a system dialog, which a screen saver cannot open. */
data class StandbyCallbacks(
    val onExit: () -> Unit = {},
    val onPage: (StandbyPage) -> Unit = {},
    val onFace: (ClockFace) -> Unit = {},
    val onAccent: (Accent) -> Unit = {},
    val onWidget: (WidgetSide, WidgetKind) -> Unit = { _, _ -> },
    val onToggleWidget: (WidgetSide, WidgetKind) -> Unit = { _, _ -> },
    val onNightMode: (NightMode) -> Unit = {},
    val onRequestCalendar: (() -> Unit)? = null,
    val onPickPhotos: (() -> Unit)? = null,
    val onClearPhotos: (() -> Unit)? = null,
)

private const val CONTROLS_MILLIS = 4_500L
private const val BURN_IN_PERIOD_MILLIS = 40 * 60_000L

/**
 * Three screens side by side: widgets, photos and the clock. Swiping sideways changes the screen, swiping up
 * or down changes the clock face or a widget, a tap shows the controls and a long press opens the editor.
 */
@Composable
fun StandbyScreen(
    state: StandbyUiState,
    clock: StandbyClock,
    callbacks: StandbyCallbacks,
    modifier: Modifier = Modifier,
    startWithControls: Boolean = false,
    startWithEditor: Boolean = false,
) {
    val settings = state.settings
    val colors = settings.accent.colors()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val pages = rememberPagerState(settings.page.ordinal) { StandbyPage.entries.size }
    val faces = rememberPagerState(settings.face.ordinal) { ClockFace.entries.size }
    ReportSettledPage(pages) { callbacks.onPage(StandbyPage.entries[it]) }
    ReportSettledPage(faces) { callbacks.onFace(ClockFace.entries[it]) }

    var controls by remember { mutableStateOf(startWithControls) }
    var controlsUse by remember { mutableIntStateOf(0) }
    var editor by remember { mutableStateOf(startWithEditor) }
    LaunchedEffect(controls, controlsUse) {
        if (controls && !startWithControls) {
            delay(CONTROLS_MILLIS)
            controls = false
        }
    }
    // The screen saver has no back dispatcher; there the system ends the dream on back.
    if (LocalOnBackPressedDispatcherOwner.current != null) {
        BackHandler(enabled = editor) { editor = false }
    }

    val minute by clock.rememberMinute()
    val radius = with(LocalDensity.current) { 7.dp.roundToPx() }
    val shift = if (settings.burnInGuard) {
        BurnInOffset.calculate(minute, BURN_IN_PERIOD_MILLIS, radius).let { (x, y) -> IntOffset(x, y) }
    } else {
        IntOffset.Zero
    }
    val night by animateFloatAsState(if (state.isNight) 1f else 0f, tween(1_600), label = "night")
    val showControls = stringResource(R.string.action_show_controls)

    CompositionLocalProvider(LocalPixelShift provides { shift }) {
        BoxWithConstraints(
            modifier
                .fillMaxSize()
                .background(Ink)
                .nightTint { night }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { if (editor) editor = false else controls = !controls },
                        onLongPress = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            controls = false
                            editor = true
                        },
                    )
                }
                .semantics {
                    onClick(showControls) {
                        controls = true
                        true
                    }
                }
                .testTag("standby_screen_root"),
        ) {
            val landscape = maxWidth > maxHeight
            HorizontalPager(pages, Modifier.fillMaxSize(), beyondViewportPageCount = 0) { index ->
                when (StandbyPage.entries[index]) {
                    StandbyPage.Widgets -> WidgetsPage(
                        state,
                        clock,
                        colors,
                        WidgetActions(callbacks.onRequestCalendar),
                        callbacks.onWidget,
                    )
                    StandbyPage.Photos -> PhotosPage(settings.photos, clock, colors, callbacks.onPickPhotos)
                    StandbyPage.Clock -> ClockPage(faces, state, clock, colors)
                }
            }

            ChargeToast(state.battery, Modifier.align(Alignment.TopCenter))

            AnimatedVisibility(
                visible = controls && !editor,
                modifier = Modifier.align(Alignment.BottomCenter),
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
            ) {
                ControlBar(
                    page = StandbyPage.entries[pages.currentPage],
                    onPage = {
                        controlsUse++
                        scope.launch { pages.animateScrollToPage(it.ordinal) }
                    },
                    onEdit = {
                        controls = false
                        editor = true
                    },
                    onExit = callbacks.onExit,
                    modifier = Modifier.padding(bottom = 20.dp),
                )
            }

            AnimatedVisibility(
                visible = editor,
                modifier = Modifier.align(if (landscape) Alignment.CenterEnd else Alignment.BottomCenter),
                enter = fadeIn() + if (landscape) slideInHorizontally { it / 3 } else slideInVertically { it / 3 },
                exit = fadeOut() + if (landscape) slideOutHorizontally { it / 3 } else slideOutVertically { it / 3 },
            ) {
                EditorPanel(
                    page = StandbyPage.entries[pages.currentPage],
                    face = ClockFace.entries[faces.currentPage],
                    state = state,
                    clock = clock,
                    callbacks = callbacks.copy(
                        onFace = { face -> scope.launch { faces.animateScrollToPage(face.ordinal) } },
                    ),
                    onClose = { editor = false },
                    modifier = if (landscape) {
                        Modifier.fillMaxHeight().widthIn(max = 360.dp)
                    } else {
                        Modifier.fillMaxWidth().heightIn(max = maxHeight * 0.55f)
                    }.padding(12.dp),
                )
            }
        }
    }
}

/** Reports a page once the user has settled on it. The page the screen opened with is not reported. */
@Composable
private fun ReportSettledPage(state: PagerState, onSettled: (Int) -> Unit) {
    val report by rememberUpdatedState(onSettled)
    LaunchedEffect(state) {
        snapshotFlow { state.settledPage }.drop(1).collect { report(it) }
    }
}
