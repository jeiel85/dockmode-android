package io.jeiel85.dockmode.util

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Phase of the moon from the time alone (Meeus, Astronomical Algorithms, ch. 48).
 *
 * [elongation] runs from 0 (new) over 90 (first quarter), 180 (full) and 270 (last quarter) back to 360.
 */
data class MoonPhase(val elongation: Double) {
    /** Lit share of the disc, 0..1. */
    val illumination: Double get() = (1 - cos(Math.toRadians(elongation))) / 2

    val isWaxing: Boolean get() = elongation < 180

    val name: Name
        get() = when (((elongation + 22.5) % 360 / 45).toInt()) {
            0 -> Name.New
            1 -> Name.WaxingCrescent
            2 -> Name.FirstQuarter
            3 -> Name.WaxingGibbous
            4 -> Name.Full
            5 -> Name.WaningGibbous
            6 -> Name.LastQuarter
            else -> Name.WaningCrescent
        }

    enum class Name {
        New,
        WaxingCrescent,
        FirstQuarter,
        WaxingGibbous,
        Full,
        WaningGibbous,
        LastQuarter,
        WaningCrescent,
    }

    companion object {
        private const val J2000_MILLIS = 946_728_000_000.0
        private const val CENTURY_MILLIS = 36_525.0 * 86_400_000.0

        fun at(millis: Long): MoonPhase {
            val t = (millis - J2000_MILLIS) / CENTURY_MILLIS
            val d = 297.8501921 + 445_267.1114034 * t
            val m = 357.5291092 + 35_999.0502909 * t
            val mp = 134.9633964 + 477_198.8675055 * t
            val elongation = d + 6.289 * sinDeg(mp) - 2.100 * sinDeg(m) + 1.274 * sinDeg(2 * d - mp) +
                0.658 * sinDeg(2 * d) + 0.214 * sinDeg(2 * mp) + 0.110 * sinDeg(d)
            return MoonPhase(((elongation % 360) + 360) % 360)
        }

        private fun sinDeg(degrees: Double) = sin(degrees * PI / 180)
    }
}
