package io.jeiel85.dockmode.domain.model

/** The three standby screens, in swipe order. */
enum class StandbyPage { Widgets, Photos, Clock }

enum class ClockFace { Bold, Dial, Sky, Flip, Serif, Words }

enum class WidgetKind { Analog, Digital, Moon, World, Month, Agenda, Battery, Alarm }

enum class Accent { Ivory, Amber, Coral, Rose, Violet, Azure, Mint, Lime }

enum class NightMode { Off, Auto, Always }

/** Which of the two widget stacks on the widget screen. */
enum class WidgetSide { Left, Right }
