package com.filipnone.dashglanceclock.clock

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GlucoseReadingTest {

    @Test
    fun trendArrowUsesTheRateAndFormatsTheValueForItsUnit() {
        assertEquals("↑↑", GlucoseReading(115f, "mg/dL", 3f, NOW).trendArrow)
        assertEquals("↗", GlucoseReading(115f, "mg/dL", 1f, NOW).trendArrow)
        assertEquals("→", GlucoseReading(115f, "mg/dL", 0f, NOW).trendArrow)
        assertEquals("↓↓", GlucoseReading(115f, "mg/dL", -3f, NOW).trendArrow)
        assertEquals("115", GlucoseReading(115f, "mg/dL", 0f, NOW).displayValue())
        assertEquals("5.6", GlucoseReading(5.6f, "mmol/L", 0f, NOW).displayValue())
    }

    @Test
    fun colorUsesUnitSpecificRangesAndMarksOldReadingsGray() {
        assertEquals(0xFFFF5252.toInt(), GlucoseReading(69f, "mg/dL", 0f, NOW).color(NOW))
        assertEquals(0xFFFFD740.toInt(), GlucoseReading(181f, "mg/dL", 0f, NOW).color(NOW))
        assertEquals(0xFF69F0AE.toInt(), GlucoseReading(100f, "mg/dL", 0f, NOW).color(NOW))
        assertEquals(0xFFFF5252.toInt(), GlucoseReading(3.8f, "mmol/L", 0f, NOW).color(NOW))
        assertEquals(0xFFFFD740.toInt(), GlucoseReading(10.1f, "mmol/L", 0f, NOW).color(NOW))
        assertEquals(0xFF888888.toInt(), GlucoseReading(100f, "mg/dL", 0f, 0L).color(NOW))
    }

    private companion object {
        const val NOW = 1_000_000L
    }
}
