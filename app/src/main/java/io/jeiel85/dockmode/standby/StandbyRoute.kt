package io.jeiel85.dockmode.standby

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.util.GalleryPermissionPrompt

@Composable
fun StandbyRoute(
    appContainer: AppContainer,
    mode: StandbyLaunchMode = StandbyLaunchMode.Activity,
    onExit: () -> Unit = {},
) {
    val viewModel: StandbyViewModel = viewModel(factory = StandbyViewModel.Factory(appContainer))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshGalleryPhotos()
    }

    when (mode) {
        StandbyLaunchMode.Activity -> ActivityStandbyScreen(state = state, viewModel = viewModel, onExit = onExit)
        // A DreamService has no ActivityResultRegistryOwner, so a permission launcher must not be composed here.
        StandbyLaunchMode.Dream -> StandbyScreen(
            state = state,
            onClockStyleChanged = viewModel::setClockStyle,
            onThemeChanged = viewModel::setSelectedThemeId,
            onExit = onExit,
            galleryPermissionPrompt = GalleryPermissionPrompt.StartFromApp,
        )
    }
}

@Composable
private fun ActivityStandbyScreen(
    state: StandbyUiState,
    viewModel: StandbyViewModel,
    onExit: () -> Unit,
) {
    val permissionToRequest = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_IMAGES
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    // Once the request is refused, the system may stop showing the dialog. Taps then close the screen again
    // and the photo frame points to the system settings instead of asking for another tap.
    var galleryRequestDenied by rememberSaveable { mutableStateOf(false) }
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { isGranted ->
        galleryRequestDenied = !isGranted
        if (isGranted) {
            viewModel.refreshGalleryPhotos()
        }
    }

    // "Keep screen on" applies to the manually started standby screen only; the system owns the screen saver.
    val view = LocalView.current
    DisposableEffect(view, state.keepScreenOn) {
        view.keepScreenOn = state.keepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    StandbyScreen(
        state = state,
        onClockStyleChanged = viewModel::setClockStyle,
        onThemeChanged = viewModel::setSelectedThemeId,
        onExit = onExit,
        galleryPermissionPrompt = if (galleryRequestDenied) {
            GalleryPermissionPrompt.OpenSystemSettings
        } else {
            GalleryPermissionPrompt.TapToAllow
        },
        onRequestGalleryPermission = { galleryLauncher.launch(permissionToRequest) },
    )
}
