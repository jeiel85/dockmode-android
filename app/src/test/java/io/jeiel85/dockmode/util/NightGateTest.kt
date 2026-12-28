package io.jeiel85.dockmode.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NightGateTest {
    private val gate = NightGate()

    private fun feed(lux: Float?, vararg seconds: Int): Boolean =
        seconds.map { gate.update(lux, 10, it * 1_000L) }.last()

    @Test
    fun `dark room turns night on only after it stays dark`() {
        assertFalse(feed(2f, 0, 1, 2))
        assertTrue(feed(2f, 3))
    }

    @Test
    fun `passing shadow does nothing`() {
        feed(2f, 0, 1, 2)
        feed(200f, 3)
        assertFalse(feed(2f, 4, 5, 6))
    }

    @Test
    fun `light of the screen itself does not end the night`() {
        feed(2f, 0, 3)
        assertTrue(feed(20f, 4, 5, 6, 7, 20))
        assertFalse(feed(60f, 21, 22, 23, 24))
    }

    @Test
    fun `device without a sensor never gets night`() {
        assertFalse(feed(null, 0, 10, 100))
    }

    @Test
    fun `clock set backwards does not switch at once`() {
        feed(2f, 100)
        assertFalse(feed(2f, 1, 2))
    }
}
