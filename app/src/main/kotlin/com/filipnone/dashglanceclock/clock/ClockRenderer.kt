package com.filipnone.dashglanceclock.clock

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import java.time.LocalDateTime
import java.util.Locale

class ClockRenderer(locale: Locale = Locale.getDefault()) {

    var palette: ClockPalette = ClockPalette.Dark

    private val analog = AnalogFace(locale)
    private val digital = DigitalFace(locale)
    private val glucoseText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }
    private val faceBounds = RectF()

    fun drawBackground(canvas: Canvas) {
        canvas.drawColor(palette.background)
    }

    fun draw(
        canvas: Canvas,
        bounds: RectF,
        now: LocalDateTime,
        design: ClockDesign,
        use24Hour: Boolean,
        glucose: GlucoseData = GlucoseRepository.latest.value,
        showGlucoseHeader: Boolean = false,
        nowMillis: Long = System.currentTimeMillis(),
        headerBounds: RectF? = null,
    ) {
        if (bounds.width() <= 0f || bounds.height() <= 0f) return
        faceBounds.set(bounds)
        if (showGlucoseHeader) {
            val headerArea = headerBounds ?: bounds
            faceBounds.top = maxOf(
                bounds.top + bounds.height() * HEADER_SPACE,
                headerArea.top + headerArea.height() * HEADER_SPACE,
            )
        }
        when (design) {
            is AnalogDesign -> analog.draw(canvas, faceBounds, now, design, palette)
            is DigitalDesign -> digital.draw(canvas, faceBounds, now, design, palette, use24Hour)
        }
        if (showGlucoseHeader) {
            drawGlucoseHeader(canvas, headerBounds ?: bounds, glucose, nowMillis)
        }
    }

    private fun drawGlucoseHeader(
        canvas: Canvas,
        bounds: RectF,
        glucose: GlucoseData,
        nowMillis: Long,
    ) {
        val nominalSize = minOf(bounds.height() * PRIMARY_TEXT_SCALE, bounds.width() * MAX_WIDTH_TEXT_SCALE)
        glucoseText.textSize = nominalSize
        val text = glucose.headerText.ifBlank { "--" }
        val maxTextWidth = bounds.width() * MAX_TEXT_WIDTH
        if (glucoseText.measureText(text) > maxTextWidth) {
            glucoseText.textSize *= maxTextWidth / glucoseText.measureText(text)
        }
        glucoseText.color = if (glucose.isStale(nowMillis)) STALE_TEXT_COLOR else palette.primaryText
        canvas.drawText(text, bounds.centerX(), bounds.top + bounds.height() * PRIMARY_BASELINE, glucoseText)

        val relativeTime = glucose.relativeTime(nowMillis)
        if (relativeTime.isNotEmpty()) {
            glucoseText.textSize = minOf(bounds.height() * SECONDARY_TEXT_SCALE, bounds.width() * MAX_WIDTH_TEXT_SCALE)
            canvas.drawText(
                relativeTime,
                bounds.centerX(),
                bounds.top + bounds.height() * SECONDARY_BASELINE,
                glucoseText,
            )
        }
    }

    private companion object {
        const val HEADER_SPACE = 0.24f
        const val PRIMARY_TEXT_SCALE = 0.08f
        const val SECONDARY_TEXT_SCALE = 0.035f
        const val MAX_WIDTH_TEXT_SCALE = 0.10f
        const val MAX_TEXT_WIDTH = 0.92f
        const val PRIMARY_BASELINE = 0.13f
        const val SECONDARY_BASELINE = 0.21f
        const val STALE_TEXT_COLOR = 0xFF888888.toInt()
    }
}
