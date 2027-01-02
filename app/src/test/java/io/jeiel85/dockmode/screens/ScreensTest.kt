package io.jeiel85.dockmode.screens

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import io.jeiel85.dockmode.data.screensaver.ScreenSaverStatus
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.ChargingState
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.domain.model.StandbyPage
import io.jeiel85.dockmode.domain.model.WidgetKind
import io.jeiel85.dockmode.home.HomeActions
import io.jeiel85.dockmode.home.HomeScreen
import io.jeiel85.dockmode.home.HomeUiState
import io.jeiel85.dockmode.settings.SettingsActions
import io.jeiel85.dockmode.settings.SettingsScreen
import io.jeiel85.dockmode.standby.StandbyCallbacks
import io.jeiel85.dockmode.standby.StandbyScreen
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.ui.theme.DockModeTheme
import io.jeiel85.dockmode.util.CalendarPanelState
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.TimeZone

/**
 * Draws every screen on several devices into app/build/screens. A screen that crashes or cannot be laid out
 * fails the test; how it looks is judged from the images.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class ScreensTest(private val shot: Shot) {
    @get:Rule
    val rule = createComposeRule()

    private val systemZone = TimeZone.getDefault()

    @Before
    fun setUp() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"))
        RuntimeEnvironment.setQualifiers(shot.device)
    }

    @After
    fun tearDown() = TimeZone.setDefault(systemZone)

    @Test
    fun draw() {
        rule.mainClock.autoAdvance = false
        rule.setContent { DockModeTheme { shot.content() } }
        rule.mainClock.advanceTimeBy(4_000L)
        rule.onRoot().captureRoboImage("build/screens/${shot.name}.png")
        shot.spokenTime?.let { rule.onAllNodesWithContentDescription(it).onFirst().assertExists() }
    }

    class Shot(
        val name: String,
        val device: String,
        val spokenTime: String? = null,
        val content: @Composable () -> Unit,
    ) {
        /** The time is drawn, not written, so a screen reader needs to be given it. */
        fun saying(time: String) = Shot(name, device, time, content)

        override fun toString() = name
    }

    companion object {
        private const val PHONE = "ko-rKR-w840dp-h378dp-land-notnight-420dpi"
        private const val PHONE_UPRIGHT = "ko-rKR-w378dp-h840dp-port-notnight-420dpi"
        private const val PHONE_EN = "en-rUS-w840dp-h378dp-land-notnight-420dpi"

        // 1919 x 1080: Google Play accepts screenshots up to twice as long as they are wide.
        private const val STORE = "ko-rKR-w853dp-h480dp-land-notnight-360dpi"
        private const val STORE_EN = "en-rUS-w853dp-h480dp-land-notnight-360dpi"
        private const val TABLET = "ko-rKR-w1024dp-h640dp-land-notnight-320dpi"

        private fun at(hour: Int, minute: Int, second: Int = 36): Long =
            LocalDateTime.of(2026, 12, 28, hour, minute, second)
                .atZone(ZoneId.of("Asia/Seoul"))
                .toInstant()
                .toEpochMilli()

        private val events = listOf(
            CalendarEventSummary(1, "주간 회의", at(11, 0), at(12, 0), false),
            CalendarEventSummary(2, "점심 약속", at(12, 30), at(13, 30), false),
            CalendarEventSummary(3, "치과 예약", at(17, 0), at(17, 40), false),
        )

        private fun state(
            settings: DockModeSettings,
            withEvents: Boolean = false,
            night: Boolean = false,
        ) = StandbyUiState(
            settings = settings,
            battery = BatteryStatus(ChargingState.Charging, 72, 48 * 60_000L),
            calendar = if (withEvents) CalendarPanelState.Events else CalendarPanelState.PermissionRequired,
            events = if (withEvents) events else emptyList(),
            nextEvent = events.first().takeIf { withEvents },
            nextAlarmMillis = at(7, 0) + 86_400_000L,
            isNight = night,
        )

        private fun standby(
            name: String,
            device: String,
            state: StandbyUiState,
            time: Long = at(10, 28),
            is24Hour: Boolean = true,
            controls: Boolean = false,
            editor: Boolean = false,
        ) = Shot(name, device) {
            StandbyScreen(
                state,
                StandbyClock({ time }, is24Hour),
                StandbyCallbacks(onRequestCalendar = {}, onPickPhotos = {}),
                startWithControls = controls,
                startWithEditor = editor,
            )
        }

        private val FACE_ACCENTS = mapOf(
            ClockFace.Bold to Accent.Coral,
            ClockFace.Dial to Accent.Azure,
            ClockFace.Flip to Accent.Ivory,
            ClockFace.Serif to Accent.Amber,
            ClockFace.Words to Accent.Mint,
        )

        private fun face(face: ClockFace) = DockModeSettings(face = face, accent = FACE_ACCENTS[face] ?: Accent.Amber)

        private fun widgets(left: WidgetKind, right: WidgetKind, accent: Accent) = DockModeSettings(
            page = StandbyPage.Widgets,
            accent = accent,
            leftWidgets = listOf(left),
            rightWidgets = listOf(right),
            leftWidget = left,
            rightWidget = right,
        )

        private val englishEvents = listOf("Team meeting", "Lunch", "Dentist").zip(events) { title, event ->
            event.copy(title = title)
        }

        private fun storeShots(prefix: String, device: String, english: Boolean): List<Shot> {
            fun shot(number: Int, state: StandbyUiState, time: Long = at(10, 28)) =
                standby("$prefix-$number", device, state, time, is24Hour = !english)

            val agenda = state(widgets(WidgetKind.Digital, WidgetKind.Agenda, Accent.Azure), withEvents = true)
            return listOf(
                shot(1, state(face(ClockFace.Bold))),
                shot(2, state(widgets(WidgetKind.Analog, WidgetKind.Month, Accent.Coral))),
                shot(3, state(face(ClockFace.Sky)), at(18, 12)),
                shot(4, state(widgets(WidgetKind.Moon, WidgetKind.Battery, Accent.Amber))),
                shot(5, state(face(ClockFace.Serif))),
                shot(6, if (english) agenda.copy(events = englishEvents) else agenda),
                shot(7, state(face(ClockFace.Flip))),
                shot(8, state(face(ClockFace.Bold), night = true), at(1, 11)),
            )
        }

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun shots(): List<Array<Any>> = buildList {
            ClockFace.entries.forEach { face ->
                add(standby("face-$face-phone", PHONE, state(face(face), withEvents = face == ClockFace.Dial)))
                val upright = standby("face-$face-upright", PHONE_UPRIGHT, state(face(face)))
                add(if (face == ClockFace.Words) upright else upright.saying("10:28"))
                add(standby("face-$face-tablet", TABLET, state(face(face))))
            }
            // An event with a real title, which is longer than the samples above, on every face.
            val longTitle = events.first().copy(title = "소그룹 | 겨울 수련회 준비 모임")
            ClockFace.entries.forEach { face ->
                val busy = state(face(face), withEvents = true)
                val withTitle = busy.copy(nextEvent = longTitle)
                add(standby("event-$face-upright", PHONE_UPRIGHT, withTitle, is24Hour = false))
                add(standby("event-$face-phone", PHONE, withTitle, is24Hour = false))
                add(standby("event-$face-short", PHONE_UPRIGHT, busy, is24Hour = false))
            }
            val endless = events.first().copy(title = "분기 계획 회의 ".repeat(30).trim())
            listOf(ClockFace.Serif, ClockFace.Words, ClockFace.Dial).forEach { face ->
                val crowded = state(face(face), withEvents = true).copy(nextEvent = endless)
                add(standby("event-$face-endless", PHONE, crowded, is24Hour = false))
                add(standby("event-$face-endless-upright", PHONE_UPRIGHT, crowded, is24Hour = false))
            }
            add(standby("face-Sky-dawn", PHONE, state(face(ClockFace.Sky)), at(6, 20)))
            add(standby("face-Sky-dusk", PHONE, state(face(ClockFace.Sky)), at(18, 12)))
            add(standby("face-Sky-night", PHONE, state(face(ClockFace.Sky)), at(22, 47)))
            add(standby("face-Words-en", PHONE_EN, state(face(ClockFace.Words)), is24Hour = false))
            val evening = standby("face-Flip-12h", PHONE, state(face(ClockFace.Flip)), at(21, 5), is24Hour = false)
            add(evening.saying("오후 9:05"))
            add(standby("night-Bold", PHONE, state(face(ClockFace.Bold), night = true), at(1, 11)))
            val nightWidgets = widgets(WidgetKind.Analog, WidgetKind.Month, Accent.Azure)
            add(standby("night-widgets", PHONE, state(nightWidgets, night = true)))
            val pairs = listOf(
                Triple(WidgetKind.Analog, WidgetKind.Month, Accent.Coral),
                Triple(WidgetKind.Digital, WidgetKind.Agenda, Accent.Azure),
                Triple(WidgetKind.Moon, WidgetKind.Battery, Accent.Amber),
                Triple(WidgetKind.World, WidgetKind.Alarm, Accent.Violet),
            )
            pairs.forEach { (left, right, accent) ->
                val shown = state(widgets(left, right, accent), withEvents = true)
                val phone = standby("widgets-$left-phone", PHONE, shown)
                add(if (left == WidgetKind.Analog || left == WidgetKind.Digital) phone.saying("10:28") else phone)
                add(standby("widgets-$left-tablet", TABLET, shown))
                add(standby("widgets-$left-upright", PHONE_UPRIGHT, shown))
            }
            storeShots("store", STORE, english = false).forEach(::add)
            storeShots("store-en", STORE_EN, english = true).forEach(::add)
            add(standby("widgets-connect", PHONE, state(widgets(WidgetKind.Digital, WidgetKind.Agenda, Accent.Mint))))
            add(standby("photos-empty", PHONE, state(DockModeSettings(page = StandbyPage.Photos))))
            add(standby("controls", PHONE, state(face(ClockFace.Bold)), controls = true))
            add(standby("editor-clock", PHONE, state(face(ClockFace.Serif)), editor = true))
            add(standby("editor-widgets", PHONE, state(DockModeSettings(page = StandbyPage.Widgets)), editor = true))
            add(standby("editor-upright", PHONE_UPRIGHT, state(face(ClockFace.Bold)), editor = true))
            listOf("phone" to PHONE_UPRIGHT, "tablet" to TABLET).forEach { (name, device) ->
                add(
                    Shot("home-$name", device) {
                        HomeScreen(
                            HomeUiState(false, state(face(ClockFace.Bold))),
                            StandbyClock({ at(10, 28) }, true),
                            ScreenSaverStatus.NotSelected,
                            HomeActions(),
                        )
                    },
                )
            }
            add(
                Shot("settings", PHONE_UPRIGHT) {
                    SettingsScreen(DockModeSettings(), hasLightSensor = true, actions = SettingsActions())
                },
            )
        }.map { arrayOf(it) }
    }
}
