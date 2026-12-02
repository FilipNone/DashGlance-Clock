package com.filipnone.dashglanceclock.media

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.filipnone.dashglanceclock.clock.GlucoseReading

class GlucoseReceiver(
    private val onReading: (GlucoseReading) -> Unit,
) : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MINUTE || !intent.hasExtra(EXTRA_GLUCOSE)) return

        val glucose = intent.getFloatExtra(EXTRA_GLUCOSE, Float.NaN)
        if (!glucose.isFinite()) return

        onReading(
            GlucoseReading(
                glucose = glucose,
                unit = intent.getStringExtra(EXTRA_UNIT) ?: DEFAULT_UNIT,
                rate = intent.getFloatExtra(EXTRA_RATE, 0f),
                time = intent.getLongExtra(EXTRA_TIME, 0L),
            ),
        )
    }

    companion object {
        const val ACTION_MINUTE = "glucodata.Minute"
        const val EXTRA_GLUCOSE = "glucose"
        const val EXTRA_UNIT = "unit"
        const val EXTRA_RATE = "rate"
        const val EXTRA_TIME = "time"
        private const val DEFAULT_UNIT = "mg/dL"
    }
}
