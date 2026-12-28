package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class MoonPhaseTest {
    private fun at(iso: String) = MoonPhase.at(Instant.parse(iso).toEpochMilli())

    // Published phase times (USNO).
    @Test
    fun `known new and full moons`() {
        assertEquals(180.0, at("2024-04-23T23:49:00Z").elongation, 1.0)
        assertEquals(180.0, at("2024-12-15T09:02:00Z").elongation, 1.0)
        val new = at("2024-04-08T18:21:00Z").elongation
        assertTrue(new < 1.0 || new > 359.0)
        assertEquals(MoonPhase.Name.New, at("2024-04-08T18:21:00Z").name)
        assertEquals(MoonPhase.Name.Full, at("2024-04-23T23:49:00Z").name)
    }

    @Test
    fun `quarters are half lit`() {
        val first = at("2024-04-15T19:13:00Z")
        assertEquals(MoonPhase.Name.FirstQuarter, first.name)
        assertEquals(0.5, first.illumination, 0.02)
        assertTrue(first.isWaxing)
    }
}
