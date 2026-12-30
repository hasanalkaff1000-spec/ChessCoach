package com.chesscoach

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class ArrowView(ctx: Context) : View(ctx) {
    private var fx = 0f; private var fy = 0f
    private var tx = 0f; private var ty = 0f
    private var warningText: String? = null

    private val p = Paint().apply {
        color = Color.argb(220, 0, 220, 80)
        strokeWidth = 12f
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }
    private val warnPaint = Paint().apply {
        color = Color.WHITE
        textSize = 42f
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
    }
    private val bgPaint = Paint().apply {
        color = Color.argb(210, 180, 0, 0)
        style = Paint.Style.FILL
    }

    fun setArrow(fromX: Int, fromY: Int, toX: Int, toY: Int) {
        fx = fromX.toFloat(); fy = fromY.toFloat()
        tx = toX.toFloat(); ty = toY.toFloat()
        invalidate()
    }

    fun setWarning(msg: String?) {
        warningText = msg
        invalidate()
    }

    override fun onDraw(c: Canvas) {
        if (warningText != null) {
            val pad = 24f
            val y = 160f
            val w = c.width.toFloat()
            c.drawRect(0f, y - 70f, w, y + 40f, bgPaint)
            c.drawText(warningText!!, w / 2f, y, warnPaint)
        }
        if (hypot(tx - fx, ty - fy) < 5) return
        c.drawLine(fx, fy, tx, ty, p)
        val ang = atan2((ty - fy).toDouble(), (tx - fx).toDouble())
        val L = 32.0
        val path = Path()
        path.moveTo(tx, ty)
        path.lineTo((tx - L * cos(ang - 0.5)).toFloat(), (ty - L * sin(ang - 0.5)).toFloat())
        path.moveTo(tx, ty)
        path.lineTo((tx - L * cos(ang + 0.5)).toFloat(), (ty - L * sin(ang + 0.5)).toFloat())
        c.drawPath(path, p)
    }
}
