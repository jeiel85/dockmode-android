package io.jeiel85.dockmode.screens

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import io.jeiel85.dockmode.domain.model.Accent
import io.jeiel85.dockmode.domain.model.BatteryStatus
import io.jeiel85.dockmode.domain.model.CalendarEventSummary
import io.jeiel85.dockmode.domain.model.ChargingState
import io.jeiel85.dockmode.domain.model.ClockFace
import io.jeiel85.dockmode.domain.model.DockModeSettings
import io.jeiel85.dockmode.standby.StandbyUiState
import io.jeiel85.dockmode.standby.draw.StandbyClock
import io.jeiel85.dockmode.standby.faces.ClockFaceView
import io.jeiel85.dockmode.ui.theme.DockModeTheme
import io.jeiel85.dockmode.ui.theme.colors
import io.jeiel85.dockmode.util.keepWords
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.TimeZone

/**
 * A calendar title must be readable on every clock face, however the phone stands. Once it shared one line with
 * the date and the time, and an upright phone showed "소그룹 |…".
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], application = Application::class)
class NextEventTest(private val face: ClockFace, private val device: String) {
    @get:Rule
    val rule = createComposeRule()

    private val systemZone = TimeZone.getDefault()

    @Before
    fun setUp() = TimeZone.setDefault(TimeZone.getTimeZone("Asia/Seoul"))

    @After
    fun tearDown() = TimeZone.setDefault(systemZone)

    private fun show(title: String) {
        RuntimeEnvironment.setQualifiers(device)
        val now = 1_798_849_800_000L // 2027-01-02 09:30 in Seoul
        val event = CalendarEventSummary(1, title, now + 30 * 60_000L, now + 90 * 60_000L, false)
        val state = StandbyUiState(
            settings = DockModeSettings(face = face),
            battery = BatteryStatus(ChargingState.Charging, 72, null),
            nextEvent = event,
        )
        rule.mainClock.autoAdvance = false
        rule.setContent {
            DockModeTheme { ClockFaceView(face, StandbyClock({ now }, false), Accent.Amber.colors(), state) }
        }
        rule.mainClock.advanceTimeBy(2_000L)
    }

    private fun SemanticsNodeInteraction.layout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        return results.single()
    }

    /** Every character is drawn: no ellipsis, nothing past the last line, no line wider than its place. */
    private fun TextLayoutResult.isWhole(): Boolean =
        (0 until lineCount).none { isLineEllipsized(it) || getLineRight(it) > size.width + 1f } &&
            getLineEnd(lineCount - 1, visibleEnd = true) == layoutInput.text.trimEnd().length

    /** The title is joined with word joiners only where it may wrap. */
    private fun titleNode(title: String): SemanticsNodeInteraction =
        rule.onNode(hasText(title) or hasText(title.keepWords()), useUnmergedTree = true)

    private fun titleLayout(title: String): TextLayoutResult = titleNode(title).layout()

    @Test
    fun aTitleOfEverydayLengthIsShownWhole() {
        val title = "소그룹 | 겨울 수련회 준비 모임"
        show(title)
        assertTrue("cut off on $face", titleLayout(title).isWhole())
    }

    @Test
    fun aVeryLongTitleIsShortenedAndKeepsTheTime() {
        val title = "분기 계획 회의 ".repeat(30).trim()
        show(title)
        val shown = titleLayout(title)
        assertTrue("${shown.lineCount} lines on $face", shown.lineCount <= 2)
        assertTrue(shown.isLineEllipsized(shown.lineCount - 1))
        val time = rule.onNodeWithText("10:00", substring = true, useUnmergedTree = true)
        assertTrue("the time is cut off on $face", time.layout().isWhole())
        // Laid out is not enough: both have to be on the screen.
        val screen = rule.onRoot().getUnclippedBoundsInRoot()
        listOf(time, titleNode(title)).map { it.getUnclippedBoundsInRoot() }.forEach {
            assertTrue("$it is outside $screen on $face", it.bottom <= screen.bottom && it.right <= screen.right)
        }
    }

    companion object {
        private const val UPRIGHT = "ko-rKR-w360dp-h780dp-port-notnight-480dpi"
        private const val SMALL = "ko-rKR-w320dp-h640dp-port-notnight-320dpi"
        private const val LYING = "ko-rKR-w780dp-h360dp-land-notnight-480dpi"

        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0} {1}")
        fun cases(): List<Array<Any>> =
            ClockFace.entries.flatMap { face -> listOf(UPRIGHT, SMALL, LYING).map { arrayOf(face, it) } }
    }
}
