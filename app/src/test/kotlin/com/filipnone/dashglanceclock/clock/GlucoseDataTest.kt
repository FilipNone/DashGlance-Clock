package com.filipnone.dashglanceclock.clock

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GlucoseDataTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @After
    fun clearRepository() {
        GlucoseRepository.update(GlucoseData())
    }

    @Test
    fun receiverParsesMinuteReadingsAndFallsBackToTheIntegerValue() {
        var received: GlucoseData? = null
        val receiver = GlucoseReceiver { received = it }

        receiver.onReceive(
            context,
            Intent(GlucoseData.ACTION_MINUTE)
                .putExtra(GlucoseData.EXTRA_VALUE, "118")
                .putExtra(GlucoseData.EXTRA_GLUCOSE, 117)
                .putExtra(GlucoseData.EXTRA_RATE, 2.5f)
                .putExtra(GlucoseData.EXTRA_DELTA, "+3")
                .putExtra(GlucoseData.EXTRA_TIME, 1234L),
        )
        assertEquals(GlucoseData("118", "↑", "+3", 1234L), received)
        assertEquals(received, GlucoseRepository.latest.value)

        receiver.onReceive(
            context,
            Intent(GlucoseData.ACTION_MINUTE).putExtra(GlucoseData.EXTRA_GLUCOSE, 105),
        )
        assertEquals(GlucoseData("105", "", "", 0L), received)
    }

    @Test
    fun receiverIgnoresUnrelatedActionsAndMinuteBroadcastsWithoutAValue() {
        var received: GlucoseData? = null
        val receiver = GlucoseReceiver { received = it }

        receiver.onReceive(context, Intent("other.action").putExtra(GlucoseData.EXTRA_GLUCOSE, 100))
        receiver.onReceive(context, Intent(GlucoseData.ACTION_MINUTE))

        assertNull(received)
    }

    @Test
    fun trendArrowUsesTheSpecifiedRateBoundariesAndOmitsNaN() {
        assertEquals("⇈", GlucoseData.trendArrow(3f))
        assertEquals("↑", GlucoseData.trendArrow(2f))
        assertEquals("↗", GlucoseData.trendArrow(1f))
        assertEquals("→", GlucoseData.trendArrow(0f))
        assertEquals("↘", GlucoseData.trendArrow(-1f))
        assertEquals("↓", GlucoseData.trendArrow(-2f))
        assertEquals("⇊", GlucoseData.trendArrow(-3f))
        assertEquals("", GlucoseData.trendArrow(Float.NaN))
        assertEquals("--", GlucoseData().headerText)
        assertEquals("118 → +3", GlucoseData("118", "→", "+3").headerText)
    }

    @Test
    fun relativeTimeFormatsRecentReadingsAndMarksOlderReadingsStaleAfterFifteenMinutes() {
        val now = 1_000_000L

        assertEquals("now", GlucoseData(timestampMs = now - 59_999L).relativeTime(now))
        assertEquals("1m ago", GlucoseData(timestampMs = now - 60_000L).relativeTime(now))
        assertEquals("2m ago", GlucoseData(timestampMs = now - 2 * 60_000L).relativeTime(now))
        assertEquals("1h ago", GlucoseData(timestampMs = now - 60 * 60_000L).relativeTime(now))
        assertEquals("", GlucoseData().relativeTime(now))
        assertEquals(false, GlucoseData(timestampMs = now - 15 * 60_000L).isStale(now))
        assertEquals(true, GlucoseData(timestampMs = now - 15 * 60_000L - 1).isStale(now))
    }
}
