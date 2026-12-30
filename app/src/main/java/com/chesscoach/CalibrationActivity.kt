package com.chesscoach

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.MotionEvent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityCalibrationBinding
import java.io.File
import java.io.FileOutputStream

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
                b.tvInfo.text = "Tap sudut kiri-atas papan, lalu kanan-bawah (pakai screenshot posisi awal)"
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
            val left = minOf(x1, x2).toInt()
            val top = minOf(y1, y2).toInt()
            val right = maxOf(x1, x2).toInt()
            val bottom = maxOf(y1, y2).toInt()

            val rect = ConfigManager.BoardRect(left, top, right, bottom)
            ConfigManager.saveRect(this, rect)

            val saved = saveTemplates(bmp, rect)
            b.tvInfo.text = if (saved > 0) {
                "✅ Kalibrasi + $saved template bidak tersimpan"
            } else {
                "✅ Kalibrasi tersimpan (template belum terbaca, cek screenshot posisi awal)"
            }
            setResult(RESULT_OK)
        }
    }

    private fun saveTemplates(bmp: Bitmap, r: ConfigManager.BoardRect): Int {
        val dir = File(filesDir, "templates")
        dir.mkdirs()

        val bw = (r.brX - r.tlX).toFloat()
        val bh = (r.brY - r.tlY).toFloat()
        val sqW = bw / 8f
        val sqH = bh / 8f
        if (sqW < 8 || sqH < 8) return 0

        val flipped = ConfigManager.loadSide(this) == "black"

        val layoutWhiteBottom = arrayOf(
            arrayOf("bR","bN","bB","bQ","bK","bB","bN","bR"),
            arrayOf("bP","bP","bP","bP","bP","bP","bP","bP"),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf("wP","wP","wP","wP","wP","wP","wP","wP"),
            arrayOf("wR","wN","wB","wQ","wK","wB","wN","wR")
        )
        val layoutBlackBottom = arrayOf(
            arrayOf("wR","wN","wB","wQ","wK","wB","wN","wR"),
            arrayOf("wP","wP","wP","wP","wP","wP","wP","wP"),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf(null,null,null,null,null,null,null,null),
            arrayOf("bP","bP","bP","bP","bP","bP","bP","bP"),
            arrayOf("bR","bN","bB","bQ","bK","bB","bN","bR")
        )
        val layout = if (flipped) layoutBlackBottom else layoutWhiteBottom

        val marginX = (sqW * 0.15f).toInt()
        val marginY = (sqH * 0.15f).toInt()
        val cropW = (sqW - 2 * marginX).toInt().coerceAtLeast(16)
        val cropH = (sqH - 2 * marginY).toInt().coerceAtLeast(16)

        val savedNames = mutableSetOf<String>()

        for (row in 0..7) {
            for (col in 0..7) {
                val name = layout[row][col] ?: continue
                if (name in savedNames) continue

                val sx = (r.tlX + col * sqW + marginX).toInt()
                val sy = (r.tlY + row * sqH + marginY).toInt()
                if (sx < 0 || sy < 0 || sx + cropW > bmp.width || sy + cropH > bmp.height) continue

                val crop = Bitmap.createBitmap(bmp, sx, sy, cropW, cropH)
                val resized = Bitmap.createScaledBitmap(crop, 64, 64, true)
                val out = File(dir, "$name.png")
                FileOutputStream(out).use { fos ->
                    resized.compress(Bitmap.CompressFormat.PNG, 100, fos)
                }
                savedNames.add(name)
            }
        }
        return savedNames.size
    }
}
