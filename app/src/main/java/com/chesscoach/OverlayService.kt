package com.chesscoach

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.WindowManager

class OverlayService : Service() {
    companion object {
        var instance: OverlayService? = null
        fun showArrow(fx: Int, fy: Int, tx: Int, ty: Int) {
            instance?.arrow?.setArrow(fx, fy, tx, ty)
        }
        fun clear() {
            instance?.arrow?.setArrow(0, 0, 0, 0)
        }
        fun showWarning(msg: String?) {
            instance?.arrow?.setWarning(msg)
        }
    }

    private lateinit var wm: WindowManager
    lateinit var arrow: ArrowView

    override fun onCreate() {
        super.onCreate()
        instance = this
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        arrow = ArrowView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        wm.addView(arrow, params)
    }

    override fun onDestroy() {
        instance = null
        try { wm.removeView(arrow) } catch (_: Exception) {}
        super.onDestroy()
    }

    override fun onBind(i: Intent?): IBinder? = null
}
