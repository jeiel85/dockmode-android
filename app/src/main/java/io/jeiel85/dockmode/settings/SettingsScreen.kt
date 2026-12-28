package io.jeiel85.dockmode.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import io.jeiel85.dockmode.AppContainer
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.permission.rememberPhotoPicker
import io.jeiel85.dockmode.ui.parts.PillButton
import io.jeiel85.dockmode.ui.parts.RowDivider
import io.jeiel85.dockmode.ui.parts.RowGroup
import io.jeiel85.dockmode.ui.parts.Segments
import io.jeiel85.dockmode.ui.parts.SwitchRow
import io.jeiel85.dockmode.ui.parts.titleRes
import io.jeiel85.dockmode.ui.theme.DockModeTheme
import io.jeiel85.dockmode.ui.theme.Ink
import io.jeiel85.dockmode.ui.theme.Paper
import io.jeiel85.dockmode.ui.theme.PaperDim
import io.jeiel85.dockmode.ui.theme.PaperFaint
import io.jeiel85.dockmode.ui.theme.colors
import io.jeiel85.dockmode.util.keepWords

@Composable
fun SettingsRoute(appContainer: AppContainer, onBack: () -> Unit) {
    val viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(appContainer))
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val photos = rememberPhotoPicker(settings.photos, viewModel::setPhotos)
    SettingsScreen(
        settings = settings,
        hasLightSensor = viewModel.hasLightSensor,
        actions = SettingsActions(
            onBack = onBack,
            onNightMode = viewModel::setNightMode,
            onNightLux = viewModel::setNightLux,
            onBurnInGuard = viewModel::setBurnInGuard,
            onKeepScreenOn = viewModel::setKeepScreenOn,
            onPickPhotos = photos.pick,
            onClearPhotos = photos.clear,
        ),
    )
}

class SettingsActions(
    val onBack: () -> Unit = {},
    val onNightMode: (NightMode) -> Unit = {},
    val onNightLux: (Int) -> Unit = {},
    val onBurnInGuard: (Boolean) -> Unit = {},
    val onKeepScreenOn: (Boolean) -> Unit = {},
    val onPickPhotos: () -> Unit = {},
    val onClearPhotos: () -> Unit = {},
)

private val LUX_STEPS = listOf(5, 10, 20, 50)

@Composable
fun SettingsScreen(settings: DockModeSettings, hasLightSensor: Boolean, actions: SettingsActions) {
    DockModeTheme(accent = settings.accent.colors().main) {
        Column(
            Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(
                Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(actions.onBack, Modifier.testTag("settings_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.action_back), tint = Paper)
                }
                Text(
                    stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = Paper,
                )
            }
            Column(
                Modifier
                    .widthIn(max = 640.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(28.dp),
            ) {
                NightGroup(settings, hasLightSensor, actions)
                RowGroup(title = stringResource(R.string.settings_screen_section)) {
                    SwitchRow(
                        stringResource(R.string.settings_keep_screen_on),
                        stringResource(R.string.settings_keep_screen_on_desc),
                        settings.keepScreenOn,
                        actions.onKeepScreenOn,
                    )
                    RowDivider()
                    SwitchRow(
                        stringResource(R.string.settings_burn_in_guard),
                        stringResource(R.string.settings_burn_in_guard_desc),
                        settings.burnInGuard,
                        actions.onBurnInGuard,
                    )
                }
                PhotoGroup(settings.photos.size, actions)
                RowGroup(title = stringResource(R.string.settings_privacy_section)) {
                    Text(
                        stringResource(R.string.settings_privacy_body).keepWords(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaperDim,
                        modifier = Modifier.padding(20.dp),
                    )
                }
                About()
            }
        }
    }
}

@Composable
private fun NightGroup(settings: DockModeSettings, hasLightSensor: Boolean, actions: SettingsActions) {
    RowGroup(title = stringResource(R.string.settings_night_section)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                stringResource(
                    when {
                        settings.nightMode == NightMode.Off -> R.string.settings_night_off_body
                        settings.nightMode == NightMode.Always -> R.string.settings_night_always_body
                        hasLightSensor -> R.string.settings_night_auto_body
                        else -> R.string.settings_night_no_sensor
                    },
                ).keepWords(),
                style = MaterialTheme.typography.bodyMedium,
                color = PaperDim,
            )
            Segments(NightMode.entries, settings.nightMode, { stringResource(it.titleRes()) }, actions.onNightMode)
        }
        if (settings.nightMode == NightMode.Auto && hasLightSensor) {
            RowDivider()
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    stringResource(R.string.settings_night_level),
                    style = MaterialTheme.typography.titleMedium,
                    color = Paper,
                )
                Segments(LUX_STEPS, settings.nightLux, { stringResource(luxLabel(it)) }, actions.onNightLux)
            }
        }
    }
}

private fun luxLabel(lux: Int): Int = when (lux) {
    5 -> R.string.night_level_dark
    10 -> R.string.night_level_dim
    20 -> R.string.night_level_soft
    else -> R.string.night_level_indoor
}

@Composable
private fun PhotoGroup(count: Int, actions: SettingsActions) {
    RowGroup(title = stringResource(R.string.photos_title)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(
                if (count == 0) {
                    stringResource(R.string.photos_body).keepWords()
                } else {
                    pluralStringResource(R.plurals.photos_count, count, count)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = PaperDim,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val label = if (count == 0) R.string.photos_pick else R.string.photos_add
                PillButton(stringResource(label), actions.onPickPhotos, primary = true)
                if (count > 0) PillButton(stringResource(R.string.photos_clear), actions.onClearPhotos)
            }
        }
    }
}

@Composable
private fun About() {
    val context = LocalContext.current
    val version = remember { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }
    Column(
        Modifier.padding(horizontal = 4.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            stringResource(R.string.app_name) + " " + version,
            style = MaterialTheme.typography.labelMedium,
            color = PaperDim,
        )
        Text(stringResource(R.string.settings_fonts), style = MaterialTheme.typography.bodySmall, color = PaperFaint)
    }
}
