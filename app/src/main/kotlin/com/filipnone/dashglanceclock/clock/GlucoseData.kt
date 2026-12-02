package com.filipnone.dashglanceclock.clock

import android.content.Intent

data class GlucoseData(
    val valueText: String = "--",
    val trendArrow: String = "",
    val deltaText: String = "",
    val timestampMs: Long = 0L,
) {
    val headerText: String
        get() = listOf(valueText, trendArrow, deltaText)
            .filter(String::isNotBlank)
            .joinToString(" ")

    fun relativeTime(nowMs: Long): String {
        if (timestampMs <= 0L) return ""
        val ageMs = (nowMs - timestampMs).coerceAtLeast(0L)
        if (ageMs < MINUTE_MS) return "now"
        val minutes = ageMs / MINUTE_MS
        return when {
            minutes < MINUTES_PER_HOUR -> "${minutes}m ago"
            minutes / MINUTES_PER_HOUR < HOURS_PER_DAY -> "${minutes / MINUTES_PER_HOUR}h ago"
            else -> "${minutes / MINUTES_PER_HOUR / HOURS_PER_DAY}d ago"
        }
    }

    fun isStale(nowMs: Long): Boolean =
        timestampMs > 0L && nowMs - timestampMs > STALE_AFTER_MS

    companion object {
        const val ACTION_MINUTE = "glucodata.Minute"
        const val EXTRA_VALUE = "glucose_string"
        const val EXTRA_GLUCOSE = "glucose"
        const val EXTRA_RATE = "rate"
        const val EXTRA_DELTA = "delta_string"
        const val EXTRA_TIME = "time"

        private const val MINUTE_MS = 60_000L
        private const val MINUTES_PER_HOUR = 60L
        private const val HOURS_PER_DAY = 24L
        private const val STALE_AFTER_MS = 15 * MINUTE_MS

        fun fromIntent(intent: Intent): GlucoseData? {
            if (intent.action != ACTION_MINUTE) return null
            val valueText = intent.getStringExtra(EXTRA_VALUE)
                ?.takeIf(String::isNotBlank)
                ?: if (intent.hasExtra(EXTRA_GLUCOSE)) {
                    intent.getIntExtra(EXTRA_GLUCOSE, 0).toString()
                } else {
                    return null
                }
            val rate = intent.getFloatExtra(EXTRA_RATE, Float.NaN)
            return GlucoseData(
                valueText = valueText,
                trendArrow = trendArrow(rate),
                deltaText = intent.getStringExtra(EXTRA_DELTA) ?: "",
                timestampMs = intent.getLongExtra(EXTRA_TIME, 0L),
            )
        }

        fun trendArrow(rate: Float): String = when {
            rate.isNaN() -> ""
            rate >= 3f -> "⇈"
            rate >= 2f -> "↑"
            rate >= 1f -> "↗"
            rate > -1f -> "→"
            rate > -2f -> "↘"
            rate > -3f -> "↓"
            else -> "⇊"
        }
    }
}
