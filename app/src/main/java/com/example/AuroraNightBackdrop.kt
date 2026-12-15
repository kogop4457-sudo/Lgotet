package com.example

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import android.os.SystemClock
import kotlin.math.sin

/** Subtle animated Aurora Night background, kept behind the app's native UI. */
class AuroraNightBackdrop(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val start = SystemClock.uptimeMillis()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        canvas.drawColor(0xFF050814.toInt())
        val t = (SystemClock.uptimeMillis() - start) / 1000f

        // Slow, soft aurora glows drift behind the interface.
        val glows = listOf(
            Triple(w * (0.20f + 0.10f * sin(t * 0.18f)), h * 0.20f, 0x553A55FF.toInt()),
            Triple(w * (0.78f + 0.08f * sin(t * 0.14f + 1.5f)), h * 0.42f, 0x5530E8FF.toInt()),
            Triple(w * (0.42f + 0.12f * sin(t * 0.11f + 2.7f)), h * 0.82f, 0x443A20D8.toInt())
        )
        for ((x, y, color) in glows) {
            paint.shader = RadialGradient(x, y, w * 0.72f,
                intArrayOf(color, color and 0x00FFFFFF, 0x00050814),
                floatArrayOf(0f, 0.42f, 1f), Shader.TileMode.CLAMP)
            canvas.drawRect(0f, 0f, w, h, paint)
        }
        paint.shader = null

        // Flowing ribbon curves with restrained cyan/blue edge glow.
        for (i in 0..2) {
            val phase = t * (0.10f + i * 0.025f) + i * 1.9f
            val path = Path().apply {
                moveTo(-w * 0.1f, h * (0.18f + i * 0.22f))
                cubicTo(w * (0.22f + 0.08f * sin(phase)), h * (0.02f + i * 0.20f),
                    w * (0.62f + 0.10f * sin(phase + 1.1f)), h * (0.52f + i * 0.10f),
                    w * 1.12f, h * (0.24f + i * 0.22f))
            }
            paint.color = if (i == 1) 0x4436E8FF else 0x332F65FF
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = h * 0.045f
            paint.strokeCap = Paint.Cap.ROUND
            canvas.drawPath(path, paint)
            paint.color = if (i == 1) 0x6636E8FF else 0x554F8BFF
            paint.strokeWidth = h * 0.006f
            canvas.drawPath(path, paint)
        }
        paint.style = Paint.Style.FILL
        postInvalidateOnAnimation()
    }
}
