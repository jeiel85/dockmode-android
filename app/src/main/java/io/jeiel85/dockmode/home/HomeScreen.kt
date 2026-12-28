package io.jeiel85.dockmode.home

import android.text.format.DateFormat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.data.screensaver.ScreenSaverStatus
import io.jeiel85.dockmode.data.screensaver.readScreenSaverStatus
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.permission.openAppSettings
import io.jeiel85.dockmode.permission.openScreenSaverSettings
import io.jeiel85.dockmode.permission.rememberCalendarRequest
import io.jeiel85.dockmode.permission.rememberPhotoPicker
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.faces.ClockFaceView
import io.jeiel85.dockmode.standby.faces.titleRes
import io.jeiel85.dockmode.standby.faces.usesAccent
import io.jeiel85.dockmode.ui.parts.AccentPicker
import io.jeiel85.dockmode.ui.parts.LinkRow
import io.jeiel85.dockmode.ui.parts.RowDivider
import io.jeiel85.dockmode.ui.parts.RowGroup
import io.jeiel85.dockmode.ui.theme.DockModeTheme
import io.jeiel85.dockmode.ui.theme.Good
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.colors
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(appContainer: AppContainer, onStartStandby: () -> Unit, onOpenSettings: () -> Unit) {
    val viewModel: HomeViewModel = viewModel(factory = HomeViewModel.Factory(appContainer))
    val loaded by viewModel.uiState.collectAsStateWithLifecycle()
    val now = viewModel.now.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clock = remember(context) { StandbyClock({ now.value }, DateFormat.is24HourFormat(context)) }
    var saver by remember { mutableStateOf(readScreenSaverStatus(context)) }
    LifecycleResumeEffect(viewModel) {
        viewModel.refreshPermission()
        saver = readScreenSaverStatus(context)
        onPauseOrDispose {}
    }
    val calendar = rememberCalendarRequest(viewModel::refreshPermission)
    val state = loaded
    val photos = rememberPhotoPicker(state?.preview?.settings?.photos.orEmpty(), viewModel::setPhotos)
    if (state == null) {
        Box(Modifier.fillMaxSize().background(Ink))
        return
    }
    HomeScreen(
        state = state,
        clock = clock,
        saver = saver,
        actions = HomeActions(
            onStart = onStartStandby,
            onOpenClock = { viewModel.showClockPage(onStartStandby) },
            onFace = viewModel::setFace,
            storedFace = viewModel::storedFace,
            onAccent = viewModel::setAccent,
            onScreenSaver = { openScreenSaverSettings(context) },
            onCalendar = { if (state.calendarGranted) openAppSettings(context) else calendar.request() },
            onPhotos = photos.pick,
            onSettings = onOpenSettings,
        ),
    )
}

class HomeActions(
    val onStart: () -> Unit = {},
    val onOpenClock: () -> Unit = {},
    val onFace: (ClockFace) -> Unit = {},
    val storedFace: suspend () -> ClockFace? = { null },
    val onAccent: (Accent) -> Unit = {},
    val onScreenSaver: () -> Unit = {},
    val onCalendar: () -> Unit = {},
    val onPhotos: () -> Unit = {},
    val onSettings: () -> Unit = {},
)

@Composable
fun HomeScreen(state: HomeUiState, clock: StandbyClock, saver: ScreenSaverStatus, actions: HomeActions) {
    val settings = state.preview.settings
    DockModeTheme(accent = settings.accent.colors().main) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (maxWidth >= 840.dp) {
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1.35f).verticalScroll(rememberScrollState()).padding(vertical = 32.dp)) {
                        Showcase(state, clock, actions)
                    }
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 32.dp)) {
                        SetupRows(state, saver, actions)
                    }
                }
            } else {
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                ) {
                    Showcase(state, clock, actions, Modifier.widthIn(max = 640.dp))
                    SetupRows(state, saver, actions, Modifier.widthIn(max = 640.dp).padding(horizontal = 20.dp))
                }
            }
        }
    }
}

/** The standby clock as it will look, live. Swiping it chooses the face. */
@Composable
private fun Showcase(state: HomeUiState, clock: StandbyClock, actions: HomeActions, modifier: Modifier = Modifier) {
    val settings = state.preview.settings
    val colors = settings.accent.colors()
    val pager = rememberPagerState(settings.face.ordinal) { ClockFace.entries.size }
    val face = ClockFace.entries[pager.currentPage]
    val scope = rememberCoroutineScope()
    var followed by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(pager) {
        snapshotFlow { pager.settledPage }.drop(1).collect {
            if (it != followed) actions.onFace(ClockFace.entries[it])
            followed = null
        }
    }
    // The face may have been changed on the standby screen; following it is not a choice made here.
    LifecycleResumeEffect(pager) {
        val follow = scope.launch {
            val stored = actions.storedFace()?.ordinal ?: return@launch
            if (stored != pager.settledPage) {
                followed = stored
                pager.scrollToPage(stored)
            }
        }
        onPauseOrDispose { follow.cancel() }
    }
    val shape = RoundedCornerShape(26.dp)
    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            color = Paper,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(bottom = 18.dp),
        )
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 20.dp),
            pageSpacing = 12.dp,
        ) { index ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.95f)
                    .clip(shape)
                    .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
                    .clickable(
                        onClickLabel = stringResource(R.string.home_start_standby),
                        onClick = actions.onOpenClock,
                    ),
            ) {
                ClockFaceView(ClockFace.entries[index], clock, colors, state.preview)
            }
        }
        Row(
            Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ClockFace.entries.indices.forEach { index ->
                val on = index == pager.currentPage
                val tone = Paper.copy(alpha = if (on) 1f else 0.25f)
                Box(Modifier.size(if (on) 18.dp else 6.dp, 6.dp).clip(CircleShape).background(tone))
            }
        }
        Text(
            stringResource(face.titleRes()),
            style = MaterialTheme.typography.titleMedium,
            color = Paper,
            modifier = Modifier.padding(top = 12.dp),
        )
        Box(
            Modifier.heightIn(min = 60.dp).padding(top = 8.dp, start = 20.dp, end = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (face.usesAccent) {
                AccentPicker(settings.accent, actions.onAccent)
            } else {
                Text(
                    stringResource(R.string.face_sky_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = PaperDim,
                    textAlign = TextAlign.Center,
                )
            }
        }
        StartButton(actions.onStart, Modifier.padding(top = 16.dp, start = 20.dp, end = 20.dp))
    }
}

@Composable
private fun StartButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("start_standby_button"),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            stringResource(R.string.home_start_standby),
            style = MaterialTheme.typography.titleMedium,
            color = Color.Black,
        )
    }
}

@Composable
private fun SetupRows(
    state: HomeUiState,
    saver: ScreenSaverStatus,
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val photoCount = state.preview.settings.photos.size
    Column(modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        RowGroup {
            LinkRow(
                title = stringResource(R.string.auto_start_title),
                body = stringResource(
                    if (saver == ScreenSaverStatus.Selected) R.string.auto_start_on_body else R.string.auto_start_body,
                ),
                onClick = actions.onScreenSaver,
                icon = Icons.Rounded.BatteryChargingFull,
                status = when (saver) {
                    ScreenSaverStatus.Selected -> stringResource(R.string.status_on)
                    ScreenSaverStatus.NotSelected -> stringResource(R.string.status_off)
                    ScreenSaverStatus.Unknown -> null
                },
                statusColor = if (saver == ScreenSaverStatus.Selected) Good else PaperDim,
                modifier = Modifier.testTag("dream_service_card"),
            )
            RowDivider()
            LinkRow(
                title = stringResource(R.string.calendar_title),
                body = stringResource(R.string.calendar_body),
                onClick = actions.onCalendar,
                icon = Icons.Rounded.CalendarMonth,
                status = stringResource(if (state.calendarGranted) R.string.status_on else R.string.status_off),
                statusColor = if (state.calendarGranted) Good else PaperDim,
                modifier = Modifier.testTag("calendar_permission_card"),
            )
            RowDivider()
            LinkRow(
                title = stringResource(R.string.photos_title),
                body = if (photoCount == 0) {
                    stringResource(R.string.photos_body)
                } else {
                    pluralStringResource(R.plurals.photos_count, photoCount, photoCount)
                },
                onClick = actions.onPhotos,
                icon = Icons.Rounded.Image,
            )
        }
        RowGroup {
            LinkRow(
                title = stringResource(R.string.settings_title),
                body = null,
                onClick = actions.onSettings,
                icon = Icons.Rounded.Settings,
                modifier = Modifier.testTag("open_settings_button"),
            )
        }
    }
}
