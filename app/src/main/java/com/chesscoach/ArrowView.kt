package com.chesscoach

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.*

class ArrowView(ctx: Context) : View(ctx) {
    private var fx = 0f; private var fy = 0f; private var tx = 0f; private var ty = 0f
    private var warningText: String? = null
    private val p = Paint().apply { color = Color.argb(230,0,230,80); strokeWidth = 16f; style = Paint.Style.STROKE; isAntiAlias = true; strokeCap = Paint.Cap.ROUND }
    private val dot = Paint().apply { color = Color.argb(230,0,230,80); style = Paint.Style.FILL; isAntiAlias = true }
    private val warnPaint = Paint().apply { color = Color.WHITE; textSize = 42f; isAntiAlias = true; textAlign = Paint.Align.CENTER }
    private val bgPaint = Paint().apply { color = Color.argb(220,180,0,0); style = Paint.Style.FILL }
    fun setArrow(fromX: Int, fromY: Int, toX: Int, toY: Int) { fx=fromX.toFloat(); fy=fromY.toFloat(); tx=toX.toFloat(); ty=toY.toFloat(); postInvalidate() }
    fun setWarning(msg: String?) { warningText = msg; postInvalidate() }
    override fun onDraw(c: Canvas) {
        super.onDraw(c)
        warningText?.let { val y=180f; c.drawRect(0f,y-70f,c.width.toFloat(),y+40f,bgPaint); c.drawText(it,c.width/2f,y,warnPaint) }
        if (hypot(tx-fx, ty-fy) < 5) return
        c.drawCircle(fx,fy,18f,dot); c.drawLine(fx,fy,tx,ty,p)
        val ang = atan2((ty-fy).toDouble(),(tx-fx).toDouble()); val L = 42.0
        val path = Path().apply { moveTo(tx,ty); lineTo((tx-L*cos(ang-0.5)).toFloat(),(ty-L*sin(ang-0.5)).toFloat()); moveTo(tx,ty); lineTo((tx-L*cos(ang+0.5)).toFloat(),(ty-L*sin(ang+0.5)).toFloat()) }
        c.drawPath(path,p)
    }
}
