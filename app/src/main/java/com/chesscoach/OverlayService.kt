package com.chesscoach

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.*
import android.provider.Settings
import android.util.Log
import android.view.WindowManager

class OverlayService : Service() {
    companion object {
        @Volatile var instance: OverlayService? = null
        private val main = Handler(Looper.getMainLooper())
        @Volatile private var pArrow: IntArray? = null
        @Volatile private var pWarn: String? = null
        fun showArrow(fx: Int, fy: Int, tx: Int, ty: Int) {
            pArrow = intArrayOf(fx,fy,tx,ty)
            main.post { instance?.arrow?.setArrow(fx,fy,tx,ty); pArrow = null }
        }
        fun clear() { pArrow = null; main.post { instance?.arrow?.setArrow(0,0,0,0) } }
        fun showWarning(msg: String?) { pWarn = msg; main.post { instance?.arrow?.setWarning(msg) } }
    }
    private lateinit var wm: WindowManager
    lateinit var arrow: ArrowView
    private var added = false
    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return }
        instance = this; wm = getSystemService(WINDOW_SERVICE) as WindowManager
        arrow = ArrowView(this).apply { setWillNotDraw(false) }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT)
        try { wm.addView(arrow, params); added = true; pArrow?.let { arrow.setArrow(it[0],it[1],it[2],it[3]) }; pWarn?.let { arrow.setWarning(it) } }
        catch (e: Exception) { instance = null; stopSelf() }
    }
    override fun onDestroy() { instance = null; if (added) try { wm.removeView(arrow) } catch (_: Exception) {}; super.onDestroy() }
    override fun onBind(i: Intent?): IBinder? = null
}
