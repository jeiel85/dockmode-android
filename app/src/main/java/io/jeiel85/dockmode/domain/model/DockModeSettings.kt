package io.jeiel85.dockmode.domain.model

data class DockModeSettings(
    val page: StandbyPage = StandbyPage.Clock,
    val face: ClockFace = ClockFace.Bold,
    val accent: Accent = Accent.Amber,
    val leftWidgets: List<WidgetKind> = DEFAULT_LEFT,
    val rightWidgets: List<WidgetKind> = DEFAULT_RIGHT,
    val leftWidget: WidgetKind = DEFAULT_LEFT.first(),
    val rightWidget: WidgetKind = DEFAULT_RIGHT.first(),
    val nightMode: NightMode = NightMode.Auto,
    val nightLux: Int = DEFAULT_NIGHT_LUX,
    val burnInGuard: Boolean = true,
    val keepScreenOn: Boolean = true,
    // Content URIs picked with the system photo picker, in the order they were added.
    val photos: List<String> = emptyList(),
) {
    fun widgets(side: WidgetSide): List<WidgetKind> = if (side == WidgetSide.Left) leftWidgets else rightWidgets

    fun currentWidget(side: WidgetSide): WidgetKind = if (side == WidgetSide.Left) leftWidget else rightWidget

    companion object {
        const val DEFAULT_NIGHT_LUX = 10
        val DEFAULT_LEFT = listOf(WidgetKind.Analog, WidgetKind.Digital, WidgetKind.Moon, WidgetKind.World)
        val DEFAULT_RIGHT = listOf(WidgetKind.Month, WidgetKind.Agenda, WidgetKind.Battery, WidgetKind.Alarm)
    }
}
