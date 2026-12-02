package com.filipnone.dashglanceclock.media

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.filipnone.dashglanceclock.clock.GlucoseReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class GlucoseReceiverTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    fun receivesTheMinuteBroadcastAndUsesTheDefaultUnit() {
        var reading: GlucoseReading? = null
        val receiver = GlucoseReceiver { reading = it }
        val intent = Intent(GlucoseReceiver.ACTION_MINUTE)
            .putExtra(GlucoseReceiver.EXTRA_GLUCOSE, 112f)
            .putExtra(GlucoseReceiver.EXTRA_RATE, -1.5f)
            .putExtra(GlucoseReceiver.EXTRA_TIME, 1234L)

        receiver.onReceive(context, intent)

        assertEquals(GlucoseReading(112f, "mg/dL", -1.5f, 1234L), reading)
    }

    @Test
    fun ignoresOtherActionsAndBroadcastsWithoutGlucose() {
        var reading: GlucoseReading? = null
        val receiver = GlucoseReceiver { reading = it }

        receiver.onReceive(context, Intent("other.action").putExtra(GlucoseReceiver.EXTRA_GLUCOSE, 100f))
        receiver.onReceive(context, Intent(GlucoseReceiver.ACTION_MINUTE))

        assertNull(reading)
    }
}
