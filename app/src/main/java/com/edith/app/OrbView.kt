package com.edith.app

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import kotlin.math.sin

class OrbView(context: Context, attrs: AttributeSet?) : View(context, attrs) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)

    override fun onDraw(canvas: Canvas) {
        val t = SystemClock.uptimeMillis()
        val x = width / 2f
        val y = height / 2f
        val r = minOf(x, y) * 0.9f
        val pulse = 1f + 0.08f * sin(t / 400.0).toFloat()
        p.color = Color.parseColor("#00E5FF")

        p.style = Paint.Style.FILL
        for (i in 4 downTo 1) {
            p.alpha = 25 * (5 - i)
            canvas.drawCircle(x, y, r * 0.11f * i * pulse, p)
        }

        p.style = Paint.Style.STROKE
        for (i in 0..2) {
            val s = r * (0.6f + 0.2f * i)
            val turn = (t / (12 + 8 * i) % 360).toFloat() * (if (i == 1) -1 else 1)
            p.strokeWidth = r * (0.05f - 0.012f * i)
            p.alpha = 230 - 60 * i
            for (k in 0..2) canvas.drawArc(x - s, y - s, x + s, y + s, turn + 120 * k, 70f, false, p)
        }
        postInvalidateOnAnimation()
    }
}
