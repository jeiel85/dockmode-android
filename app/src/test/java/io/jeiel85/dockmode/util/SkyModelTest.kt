package io.jeiel85.dockmode.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SkyModelTest {
    @Test
    fun `every minute has an opaque sky and a body on its path`() {
        for (minute in 0 until 24 * 60) {
            val sky = SkyModel.at(minute)
            listOf(sky.top, sky.middle, sky.horizon).forEach { assertEquals(0xFFL, it shr 24) }
            assertTrue(sky.path in 0f..1f)
            assertTrue(sky.stars in 0f..1f)
        }
    }

    @Test
    fun `sun by day and moon by night`() {
        assertTrue(SkyModel.at(13 * 60).isDay)
        assertEquals(0f, SkyModel.at(13 * 60).stars)
        assertFalse(SkyModel.at(0).isDay)
        assertEquals(1f, SkyModel.at(0).stars)
        assertEquals(0f, SkyModel.at(SkyModel.SUNRISE).path)
        assertEquals(0f, SkyModel.at(SkyModel.SUNSET).path)
    }

    @Test
    fun `no jump at midnight`() {
        assertEquals(SkyModel.at(0).top, SkyModel.at(24 * 60 - 1).top)
    }
}
