package io.jeiel85.dockmode.util

import kotlin.math.PI
import kotlin.math.sin

/**
 * Colours of a stylised sky over 24 hours. It follows the clock, not the real sunrise of a place:
 * that would need the location, which the app does not ask for.
 */
data class SkyModel(
    val top: Long,
    val middle: Long,
    val horizon: Long,
    /** 0 = no stars, 1 = all stars. */
    val stars: Float,
    /** Position of the sun or moon along its path, 0 (rising) to 1 (setting). */
    val path: Float,
    val isDay: Boolean,
) {
    /** Height above the horizon, 0..1. */
    val altitude: Float get() = sin(path * PI).toFloat()

    private class Key(val minute: Int, val top: Long, val middle: Long, val horizon: Long, val stars: Float)

    companion object {
        const val SUNRISE = 6 * 60 + 15
        const val SUNSET = 18 * 60 + 45
        private const val DAY = 24 * 60

        private val KEYS = listOf(
            Key(0, 0xFF02040F, 0xFF081026, 0xFF14203F, 1f),
            Key(4 * 60 + 30, 0xFF030616, 0xFF0C1636, 0xFF1F2B55, 1f),
            Key(5 * 60 + 40, 0xFF111C49, 0xFF4A3F7A, 0xFFE07A5F, 0.35f),
            Key(6 * 60 + 30, 0xFF2E5596, 0xFF9C8FB4, 0xFFFFB46B, 0f),
            Key(8 * 60, 0xFF2B72C4, 0xFF6BAAE3, 0xFFD6E9F2, 0f),
            Key(13 * 60, 0xFF1C66C2, 0xFF509BE0, 0xFFB9DEF3, 0f),
            Key(16 * 60 + 30, 0xFF2A6BB5, 0xFF7FAAD0, 0xFFF3D7A6, 0f),
            Key(18 * 60 + 15, 0xFF2B3E7E, 0xFFB45F7C, 0xFFFF9548, 0f),
            Key(19 * 60 + 10, 0xFF141B4B, 0xFF573A76, 0xFFD9605A, 0.3f),
            Key(20 * 60 + 30, 0xFF050A22, 0xFF101A42, 0xFF2A2F62, 0.9f),
            Key(DAY, 0xFF02040F, 0xFF081026, 0xFF14203F, 1f),
        )

        fun at(minuteOfDay: Int): SkyModel {
            val minute = minuteOfDay.coerceIn(0, DAY - 1)
            val next = KEYS.indexOfFirst { it.minute > minute }
            val a = KEYS[next - 1]
            val b = KEYS[next]
            val t = (minute - a.minute).toFloat() / (b.minute - a.minute)
            val isDay = minute in SUNRISE until SUNSET
            val path = if (isDay) {
                (minute - SUNRISE).toFloat() / (SUNSET - SUNRISE)
            } else {
                ((minute - SUNSET + DAY) % DAY).toFloat() / (DAY - SUNSET + SUNRISE)
            }
            return SkyModel(
                top = mix(a.top, b.top, t),
                middle = mix(a.middle, b.middle, t),
                horizon = mix(a.horizon, b.horizon, t),
                stars = a.stars + (b.stars - a.stars) * t,
                path = path,
                isDay = isDay,
            )
        }

        private fun mix(a: Long, b: Long, t: Float): Long {
            var out = 0L
            for (shift in intArrayOf(24, 16, 8, 0)) {
                val x = a shr shift and 0xFF
                val y = b shr shift and 0xFF
                out = out or ((x + (y - x) * t).toLong() shl shift)
            }
            return out
        }
    }
}
