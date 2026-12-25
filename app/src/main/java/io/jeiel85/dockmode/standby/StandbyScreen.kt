package io.jeiel85.dockmode.standby

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.jeiel85.dockmode.R
import io.jeiel85.dockmode.domain.model.ClockStyle
import io.jeiel85.dockmode.domain.model.StandbyThemePreset
import io.jeiel85.dockmode.standby.presets.BatteryDockPreset
import io.jeiel85.dockmode.standby.presets.CalendarBoardPreset
import io.jeiel85.dockmode.standby.presets.DigitalClockPreset
import io.jeiel85.dockmode.standby.presets.MinimalClockPreset
import io.jeiel85.dockmode.standby.presets.OledNightClockPreset
import io.jeiel85.dockmode.standby.presets.PhotoFramePreset
import io.jeiel85.dockmode.standby.presets.SplitDashboardPreset
import io.jeiel85.dockmode.standby.presets.WarmBedsidePreset
import io.jeiel85.dockmode.standby.theme.StandbyThemeRegistry
import io.jeiel85.dockmode.util.BurnInOffset
import io.jeiel85.dockmode.util.GalleryPermission
import io.jeiel85.dockmode.util.GalleryPermissionPrompt
import java.util.Locale

@Composable
fun StandbyScreen(
    state: StandbyUiState,
    onClockStyleChanged: (ClockStyle) -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onThemeChanged: (String) -> Unit = {},
    onExit: () -> Unit = {},
    // The screen saver cannot show a permission dialog, so it is the default.
    galleryPermissionPrompt: GalleryPermissionPrompt = GalleryPermissionPrompt.StartFromApp,
    onRequestGalleryPermission: () -> Unit = {},
) {
    val configuration = LocalConfiguration.current
    val locale: Locale = configuration.locales.get(0) ?: Locale.getDefault()

    // 1. Fetch current theme preset. Force dark theme under low lux active
    val effectiveThemeId = if (state.nightModeActiveBySensor) "oled_pure_black" else state.selectedThemeId
    val theme = StandbyThemeRegistry.findById(effectiveThemeId)

    // 2. Calculate Burn-in Protection offsets
    val (dx, dy) = if (state.burnInGuard || theme.id == "oled_pure_black" || state.clockStyle == ClockStyle.OledNight) {
        BurnInOffset.calculate(state.nowMillis)
    } else {
        0 to 0
    }

    // 3. Dynamic Background rendering (Gradients for Midnight/Aurora)
    val backgroundModifier = theme.backgroundModifier()

    // 4. Gesture Detection (Swipe to change preset, Tap to finish)
    // pointerInput(Unit) keeps its first lambdas, so read the latest values through state holders.
    val currentState by rememberUpdatedState(state)
    val currentOnClockStyleChanged by rememberUpdatedState(onClockStyleChanged)
    val currentOnExit by rememberUpdatedState(onExit)
    val currentGalleryPermissionPrompt by rememberUpdatedState(galleryPermissionPrompt)
    val currentOnRequestGalleryPermission by rememberUpdatedState(onRequestGalleryPermission)
    var dragAccumulator by remember { mutableFloatStateOf(0f) }
    val gestureModifier = Modifier.pointerInput(Unit) {
        detectDragGestures(
            onDragStart = { dragAccumulator = 0f },
            onDrag = { change, dragAmount ->
                change.consume()
                dragAccumulator += dragAmount.x
            },
            onDragEnd = {
                val swipeThreshold = 100f
                if (dragAccumulator > swipeThreshold) {
                    // Swipe Right -> Previous style
                    currentOnClockStyleChanged(currentState.clockStyle.shifted(-1))
                } else if (dragAccumulator < -swipeThreshold) {
                    // Swipe Left -> Next style
                    currentOnClockStyleChanged(currentState.clockStyle.shifted(1))
                }
            },
        )
    }.pointerInput(Unit) {
        detectTapGestures(
            onTap = {
                val shouldRequestGalleryPermission = GalleryPermission.shouldRequestOnTap(
                    clockStyle = currentState.clockStyle,
                    hasPermission = currentState.galleryPermissionState,
                    prompt = currentGalleryPermissionPrompt,
                )
                if (shouldRequestGalleryPermission) {
                    currentOnRequestGalleryPermission()
                } else {
                    currentOnExit()
                }
            },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(backgroundModifier)
            .then(gestureModifier)
            .testTag("standby_screen_root"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(dx, dy) }
                .padding(24.dp),
        ) {
            RenderPreset(
                clockStyle = state.clockStyle,
                state = state,
                theme = theme,
                locale = locale,
                galleryPermissionPrompt = galleryPermissionPrompt,
            )
        }

        // Close Button overlay
        Box(
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopEnd),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.08f))
                    .clickable { onExit() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(id = R.string.action_close_standby),
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private fun StandbyThemePreset.backgroundModifier(): Modifier = when (id) {
    "midnight_glass" -> Modifier.background(
        Brush.radialGradient(
            colors = listOf(Color(0xFF1E1B4B), backgroundColor),
            center = Offset(400f, 300f),
            radius = 1200f,
        ),
    )
    "aurora_gradient" -> Modifier.background(
        Brush.linearGradient(
            colors = listOf(Color(0xFF03001E), Color(0xFF7303C0), Color(0xFFEC38BC)),
            start = Offset(0f, 0f),
            end = Offset(1000f, 800f),
        ),
    )
    else -> Modifier.background(backgroundColor)
}

// Style reached by swiping [step] positions through the style list, wrapping around at both ends.
private fun ClockStyle.shifted(step: Int): ClockStyle {
    val styles = ClockStyle.values()
    return styles[(ordinal + step + styles.size) % styles.size]
}

@Composable
private fun RenderPreset(
    clockStyle: ClockStyle,
    state: StandbyUiState,
    theme: StandbyThemePreset,
    locale: Locale,
    galleryPermissionPrompt: GalleryPermissionPrompt,
) {
    when (clockStyle) {
        ClockStyle.Minimal -> MinimalClockPreset(state, theme, locale)
        ClockStyle.WarmBedside -> WarmBedsidePreset(state, theme, locale)
        ClockStyle.OledNight -> OledNightClockPreset(state, theme, locale)
        ClockStyle.SplitDashboard -> SplitDashboardPreset(state, theme, locale)
        ClockStyle.CalendarFocus -> CalendarBoardPreset(state, theme, locale)
        ClockStyle.BatteryDock -> BatteryDockPreset(state, theme, locale)
        ClockStyle.PhotoFrame -> PhotoFramePreset(state, theme, locale, galleryPermissionPrompt)
        ClockStyle.Digital -> DigitalClockPreset(state, theme, locale)
    }
}
