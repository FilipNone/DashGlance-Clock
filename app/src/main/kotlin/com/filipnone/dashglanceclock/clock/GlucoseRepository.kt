package com.filipnone.dashglanceclock.clock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

object GlucoseRepository {
    private val mutableLatest = MutableStateFlow(GlucoseData())

    val latest: StateFlow<GlucoseData> = mutableLatest.asStateFlow()

    fun update(data: GlucoseData) {
        mutableLatest.update { data }
    }
}
