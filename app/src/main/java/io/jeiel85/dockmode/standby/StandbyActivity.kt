package io.jeiel85.dockmode.standby

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.jeiel85.dockmode.DockModeApplication
import io.jeiel85.dockmode.ui.theme.DockModeTheme

class StandbyActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        val container = (application as DockModeApplication).container
        setContent {
            DockModeTheme {
                StandbyRoute(appContainer = container, mode = StandbyLaunchMode.Activity, onExit = { finish() })
            }
        }
    }
}
