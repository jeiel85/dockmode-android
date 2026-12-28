package io.jeiel85.dockmode.util

/**
 * Turns ambient light readings into a steady day/night decision.
 *
 * The room must stay dark (or bright) for [HOLD_MILLIS] before the screen changes, so a passing shadow
 * does nothing. Leaving night needs clearly more light than entering it, because the screen itself
 * lights the sensor a little and would otherwise make the two states flip back and forth.
 */
class NightGate {
    var isNight: Boolean = false
        private set
    private var changeSince: Long? = null

    fun update(lux: Float?, thresholdLux: Int, nowMillis: Long): Boolean {
        val wantsNight = when {
            lux == null -> false
            isNight -> lux < thresholdLux * 2f + EXIT_MARGIN_LUX
            else -> lux <= thresholdLux
        }
        if (wantsNight == isNight) {
            changeSince = null
            return isNight
        }
        val since = changeSince?.takeIf { it <= nowMillis } ?: nowMillis.also { changeSince = it }
        if (nowMillis - since >= HOLD_MILLIS) {
            isNight = wantsNight
            changeSince = null
        }
        return isNight
    }

    fun reset() {
        isNight = false
        changeSince = null
    }

    companion object {
        const val HOLD_MILLIS = 3_000L
        const val EXIT_MARGIN_LUX = 5f
    }
}
