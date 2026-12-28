package io.jeiel85.dockmode.standby

import android.text.format.DateFormat
import android.view.Window
import android.view.WindowManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.permission.rememberCalendarRequest
import io.jeiel85.dockmode.permission.rememberPhotoPicker
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.ui.theme.Ink

@Composable
fun StandbyRoute(
    appContainer: AppContainer,
    window: Window?,
    mode: StandbyLaunchMode,
    onExit: () -> Unit,
) {
    val viewModel: StandbyViewModel = viewModel(factory = StandbyViewModel.Factory(appContainer))
    val loaded by viewModel.uiState.collectAsStateWithLifecycle()
    val now = viewModel.now.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clock = remember(context) {
        StandbyClock(millis = { now.value }, is24Hour = DateFormat.is24HourFormat(context))
    }

    val state = loaded
    if (state == null) {
        Box(Modifier.fillMaxSize().background(Ink))
        return
    }
    var editing by remember { mutableStateOf(false) }
    NightBrightness(window, state.isNight && !editing)

    val base = StandbyCallbacks(
        onExit = onExit,
        onEditing = { editing = it },
        onPage = viewModel::setPage,
        onFace = viewModel::setFace,
        onAccent = viewModel::setAccent,
        onWidget = viewModel::setCurrentWidget,
        onToggleWidget = viewModel::toggleWidget,
        onNightMode = viewModel::setNightMode,
    )
    when (mode) {
        // A DreamService has no ActivityResultRegistryOwner, so nothing that opens a system dialog is composed.
        StandbyLaunchMode.Dream -> StandbyScreen(state, clock, base)
        StandbyLaunchMode.Activity -> {
            KeepScreenOn(state.settings.keepScreenOn)
            val calendar = rememberCalendarRequest { viewModel.refreshCalendar() }
            val picker = rememberPhotoPicker(state.settings.photos, viewModel::setPhotos)
            StandbyScreen(
                state,
                clock,
                base.copy(
                    onRequestCalendar = calendar.request,
                    onPickPhotos = picker.pick,
                    onClearPhotos = picker.clear,
                ),
            )
        }
    }
}

/** Applies to the manually started standby screen only; the system owns the screen saver. */
@Composable
private fun KeepScreenOn(enabled: Boolean) {
    val view = LocalView.current
    DisposableEffect(view, enabled) {
        view.keepScreenOn = enabled
        onDispose { view.keepScreenOn = false }
    }
}

@Composable
private fun NightBrightness(window: Window?, isNight: Boolean) {
    DisposableEffect(window, isNight) {
        window?.setBrightness(if (isNight) NIGHT_BRIGHTNESS else WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE)
        onDispose { window?.setBrightness(WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE) }
    }
}

private fun Window.setBrightness(value: Float) {
    attributes = attributes.apply { screenBrightness = value }
}

private const val NIGHT_BRIGHTNESS = 0.02f
