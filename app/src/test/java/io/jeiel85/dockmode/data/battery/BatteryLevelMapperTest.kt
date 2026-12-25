package io.jeiel85.dockmode.data.battery

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryLevelMapperTest {

    @Test
    fun `level on a 100 scale is returned as is`() {
        assertEquals(82, BatteryLevelMapper.percent(level = 82, scale = 100))
        assertEquals(0, BatteryLevelMapper.percent(level = 0, scale = 100))
        assertEquals(100, BatteryLevelMapper.percent(level = 100, scale = 100))
    }

    @Test
    fun `level is scaled and rounded when the scale is not 100`() {
        assertEquals(50, BatteryLevelMapper.percent(level = 100, scale = 200))
        assertEquals(33, BatteryLevelMapper.percent(level = 1, scale = 3))
        assertEquals(67, BatteryLevelMapper.percent(level = 2, scale = 3))
    }

    @Test
    fun `missing level or scale gives no percentage`() {
        assertNull(BatteryLevelMapper.percent(level = -1, scale = 100))
        assertNull(BatteryLevelMapper.percent(level = 50, scale = -1))
        assertNull(BatteryLevelMapper.percent(level = 50, scale = 0))
    }

    @Test
    fun `level above the scale is capped at 100`() {
        assertEquals(100, BatteryLevelMapper.percent(level = 120, scale = 100))
    }
}
