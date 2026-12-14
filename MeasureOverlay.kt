package com.sentrapulse.smartarmeasure

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PointF
import android.view.MotionEvent
import android.view.View

class MeasureOverlay(context: Context, private val onComplete: (PointF, PointF) -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val points = mutableListOf<PointF>()
    var isCalibrating: Boolean = false
        private set
    private var accepting = false

    fun beginCalibration() { points.clear(); isCalibrating = true; accepting = true; invalidate() }
    fun beginMeasurement() { points.clear(); isCalibrating = false; accepting = true; invalidate() }
    fun clear() { points.clear(); accepting = false; invalidate() }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (points.isNotEmpty()) {
            paint.color = Color.rgb(0, 230, 190); paint.strokeWidth = 5f; paint.style = Paint.Style.STROKE
            if (points.size == 2) canvas.drawLine(points[0].x, points[0].y, points[1].x, points[1].y, paint)
            paint.style = Paint.Style.FILL
            points.forEachIndexed { index, p ->
                canvas.drawCircle(p.x, p.y, 10f, paint)
                paint.textSize = 32f; canvas.drawText(if (index == 0) "A" else "B", p.x + 14f, p.y - 14f, paint)
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP && accepting) {
            points.add(PointF(event.x, event.y))
            invalidate()
            if (points.size == 2) {
                accepting = false
                onComplete(points[0], points[1])
            }
            return true
        }
        return true
    }
}
