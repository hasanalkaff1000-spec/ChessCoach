package com.chesscoach

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.util.Log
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
    private var added = false

    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            Log.e("Coach", "Izin overlay belum ada")
            stopSelf()
            return
        }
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
        try {
            wm.addView(arrow, params)
            added = true
        } catch (e: Exception) {
            Log.e("Coach", "Gagal tambah overlay", e)
            instance = null
            stopSelf()
        }
    }

    override fun onDestroy() {
        instance = null
        if (added) {
            try { wm.removeView(arrow) } catch (_: Exception) {}
        }
        super.onDestroy()
    }

    override fun onBind(i: Intent?): IBinder? = null
}
