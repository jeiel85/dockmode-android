package io.jeiel85.dockmode.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** The app is dark only: it is mostly looked at from a bedside or a desk at night. */
@Composable
fun DockModeTheme(accent: Color = Paper, content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = accent,
            onPrimary = Ink,
            secondary = accent,
            onSecondary = Ink,
            background = Ink,
            onBackground = Paper,
            surface = Panel,
            onSurface = Paper,
            surfaceVariant = PanelRaised,
            onSurfaceVariant = PaperDim,
            outline = PaperFaint,
            error = Danger,
        ),
        typography = DockModeTypography,
        content = content,
    )
}
