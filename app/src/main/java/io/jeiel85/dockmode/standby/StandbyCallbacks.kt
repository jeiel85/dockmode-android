package io.jeiel85.dockmode.standby

import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.NightMode
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.domain.model.WidgetSide

/** What the standby screen reports back. The nullable ones need a system dialog, which a screen saver cannot open. */
data class StandbyCallbacks(
    val onExit: () -> Unit = {},
    val onEditing: (Boolean) -> Unit = {},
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
