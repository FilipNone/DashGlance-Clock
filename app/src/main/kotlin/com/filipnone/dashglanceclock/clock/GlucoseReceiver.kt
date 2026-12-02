package com.filipnone.dashglanceclock.clock

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class GlucoseReceiver() : BroadcastReceiver() {

    var onReading: ((GlucoseData) -> Unit)? = null

    constructor(onReading: (GlucoseData) -> Unit) : this() {
        this.onReading = onReading
    }

    override fun onReceive(context: Context, intent: Intent) {
        val reading = GlucoseData.fromIntent(intent) ?: return
        GlucoseRepository.update(reading)
        onReading?.invoke(reading)
    }
}
