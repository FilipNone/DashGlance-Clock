package com.filipnone.dashglanceclock.clock

import android.graphics.Canvas
import android.graphics.Color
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
    }
    private val glucoseBackground = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = GLUCOSE_BACKGROUND
    }
    private val glucosePill = RectF()

    fun drawBackground(canvas: Canvas) {
        canvas.drawColor(palette.background)
    }

    fun draw(
        canvas: Canvas,
        bounds: RectF,
        now: LocalDateTime,
        design: ClockDesign,
        use24Hour: Boolean,
        glucose: GlucoseReading? = null,
        glucoseTextScale: Float = 0.16f,
        glucosePosition: GlucosePosition = GlucosePosition.BOTTOM_CENTER,
        nowMillis: Long = System.currentTimeMillis(),
        glucoseBounds: RectF? = null,
    ) {
        if (bounds.width() <= 0f || bounds.height() <= 0f) return
        when (design) {
            is AnalogDesign -> analog.draw(canvas, bounds, now, design, palette)
            is DigitalDesign -> digital.draw(canvas, bounds, now, design, palette, use24Hour)
        }
        glucose?.let {
            drawGlucose(
                canvas,
                it,
                glucoseTextScale,
                glucosePosition,
                nowMillis,
                glucoseBounds ?: RectF(0f, 0f, canvas.width.toFloat(), canvas.height.toFloat()),
            )
        }
    }

    private fun drawGlucose(
        canvas: Canvas,
        reading: GlucoseReading,
        textScale: Float,
        position: GlucosePosition,
        nowMillis: Long,
        bounds: RectF,
    ) {
        val width = bounds.width()
        val height = bounds.height()
        val textSize = height * textScale.coerceIn(0.10f, 0.28f)
        glucoseText.textSize = textSize
        glucoseText.color = reading.color(nowMillis)
        val text = reading.displayText()
        val padding = textSize * PILL_PADDING_SCALE
        val textWidth = glucoseText.measureText(text)
        val centerX = when (position) {
            GlucosePosition.BOTTOM_CENTER -> bounds.left + width / 2f
            GlucosePosition.TOP_RIGHT -> bounds.right - width * EDGE_PADDING - padding
            GlucosePosition.TOP_LEFT -> bounds.left + width * EDGE_PADDING + padding
        }
        val baseline = when (position) {
            GlucosePosition.BOTTOM_CENTER -> bounds.top + height * BOTTOM_BASELINE
            GlucosePosition.TOP_RIGHT,
            GlucosePosition.TOP_LEFT -> bounds.top + height * EDGE_PADDING + textSize + padding
        }
        val textLeft = when (position) {
            GlucosePosition.BOTTOM_CENTER -> centerX - textWidth / 2f
            GlucosePosition.TOP_RIGHT -> centerX - textWidth
            GlucosePosition.TOP_LEFT -> centerX
        }
        glucosePill.set(
            textLeft - padding,
            baseline - textSize - padding,
            textLeft + textWidth + padding,
            baseline + padding * 0.35f,
        )
        canvas.drawRoundRect(
            glucosePill,
            textSize * PILL_CORNER_SCALE,
            textSize * PILL_CORNER_SCALE,
            glucoseBackground,
        )
        canvas.drawText(text, textLeft, baseline, glucoseText)
    }

    private companion object {
        const val GLUCOSE_BACKGROUND = 0xB3000000.toInt()
        const val EDGE_PADDING = 0.06f
        const val BOTTOM_BASELINE = 0.86f
        const val PILL_PADDING_SCALE = 0.28f
        const val PILL_CORNER_SCALE = 0.24f
    }
}
