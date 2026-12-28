package io.jeiel85.dockmode.standby.widgets

/** What a widget can ask the host for. Null when the host cannot do it (screen saver). */
class WidgetActions(val onRequestCalendar: (() -> Unit)? = null)
