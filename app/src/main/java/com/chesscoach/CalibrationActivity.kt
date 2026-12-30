package com.chesscoach

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityCalibrationBinding

class CalibrationActivity : AppCompatActivity() {
    private lateinit var b: ActivityCalibrationBinding
    private var image: Bitmap? = null
    private val taps = mutableListOf<Pair<Float, Float>>()

    private val picker = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        res.data?.data?.let { uri ->
            contentResolver.openInputStream(uri)?.use { image = BitmapFactory.decodeStream(it) }
            image?.let {
                b.ivCal.setImageBitmap(it)
                b.tvInfo.text = "Tap sudut kiri-atas papan, lalu kanan-bawah"
                taps.clear()
            }
        }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityCalibrationBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnPick.setOnClickListener {
            picker.launch(Intent(Intent.ACTION_GET_CONTENT).apply { type = "image/*" })
        }

        b.ivCal.setOnTouchListener { _, ev ->
            if (ev.action == MotionEvent.ACTION_DOWN) handleTap(ev.x, ev.y)
            true
        }
    }

    private fun handleTap(x: Float, y: Float) {
        val bmp = image ?: return
        val iv = b.ivCal
        val vw = iv.width.toFloat(); val vh = iv.height.toFloat()
        val iw = bmp.width.toFloat(); val ih = bmp.height.toFloat()
        if (vw <= 0f || vh <= 0f) return

        val scale = minOf(vw / iw, vh / ih)
        val dw = iw * scale; val dh = ih * scale
        val ox = (vw - dw) / 2; val oy = (vh - dh) / 2
        val rx = x - ox; val ry = y - oy
        if (rx < 0 || rx > dw || ry < 0 || ry > dh) return

        val imgX = (rx / scale).toInt()
        val imgY = (ry / scale).toInt()
        taps.add(imgX.toFloat() to imgY.toFloat())
        b.tvInfo.text = "Tap ${taps.size}/2: ($imgX, $imgY)"

        if (taps.size == 2) {
            val (x1, y1) = taps[0]
            val (x2, y2) = taps[1]
            val r = ConfigManager.BoardRect(
                minOf(x1, x2).toInt(), minOf(y1, y2).toInt(),
                maxOf(x1, x2).toInt(), maxOf(y1, y2).toInt()
            )
            ConfigManager.saveRect(this, r)
            b.tvInfo.text = "✅ Tersimpan: $r"
            setResult(RESULT_OK)
            finish()
        }
    }
}
