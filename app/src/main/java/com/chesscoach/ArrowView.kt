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
    private val p = Paint().apply {
        color = Color.argb(220, 0, 220, 80)
        strokeWidth = 12f
        style = Paint.Style.STROKE
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }

    fun setArrow(fromX: Int, fromY: Int, toX: Int, toY: Int) {
        fx = fromX.toFloat(); fy = fromY.toFloat()
        tx = toX.toFloat(); ty = toY.toFloat()
        invalidate()
    }

    override fun onDraw(c: Canvas) {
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
