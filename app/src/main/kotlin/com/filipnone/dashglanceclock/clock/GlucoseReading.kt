package com.filipnone.dashglanceclock.clock

import java.util.Locale

data class GlucoseReading(
    val glucose: Float,
    val unit: String,
    val rate: Float,
    val time: Long,
) {
    val trendArrow: String
        get() = when {
            rate >= 3f -> "↑↑"
            rate >= 2f -> "↑"
            rate >= 1f -> "↗"
            rate > -1f -> "→"
            rate > -2f -> "↘"
            rate > -3f -> "↓"
            else -> "↓↓"
        }

    fun displayValue(): String = if (unit.contains("mmol", ignoreCase = true)) {
        String.format(Locale.getDefault(), "%.1f", glucose)
    } else {
        String.format(Locale.getDefault(), "%.0f", glucose)
    }

    fun displayText(): String = "${displayValue()} $trendArrow"

    fun color(nowMillis: Long): Int = when {
        nowMillis - time > STALE_AFTER_MILLIS -> STALE_COLOR
        unit.contains("mmol", ignoreCase = true) && glucose < 3.9f -> LOW_COLOR
        unit.contains("mmol", ignoreCase = true) && glucose > 10.0f -> HIGH_COLOR
        unit.contains("mmol", ignoreCase = true) -> IN_RANGE_COLOR
        glucose < 70f -> LOW_COLOR
        glucose > 180f -> HIGH_COLOR
        else -> IN_RANGE_COLOR
    }

    private companion object {
        const val STALE_AFTER_MILLIS = 10 * 60 * 1000L
        const val LOW_COLOR = 0xFFFF5252.toInt()
        const val HIGH_COLOR = 0xFFFFD740.toInt()
        const val IN_RANGE_COLOR = 0xFF69F0AE.toInt()
        const val STALE_COLOR = 0xFF888888.toInt()
    }
}

enum class GlucosePosition {
    BOTTOM_CENTER,
    TOP_RIGHT,
    TOP_LEFT;

    companion object {
        fun fromName(name: String?): GlucosePosition =
            entries.firstOrNull { it.name == name } ?: BOTTOM_CENTER
    }
}
