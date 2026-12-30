package com.chesscoach

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc

class BoardReader(
    private val ctx: Context,
    private val tlX: Int, private val tlY: Int,
    private val brX: Int, private val brY: Int,
    private val flipped: Boolean = false
) {
    private val templates = mutableMapOf<String, Mat>()

    init {
        if (!OpenCVLoader.initLocal()) {
            Log.e("Coach", "OpenCV init gagal")
        }
        val names = listOf("wK","wQ","wR","wB","wN","wP","bK","bQ","bR","bB","bN","bP")
        for (name in names) {
            try {
                ctx.assets.open("templates/$name.png").use { ins ->
                    val bmp = BitmapFactory.decodeStream(ins)
                    val m = Mat()
                    Utils.bitmapToMat(bmp, m)
                    val resized = Mat()
                    Imgproc.resize(m, resized, Size(64.0, 64.0))
                    templates[name] = resized
                }
            } catch (e: Exception) {
                Log.w("Coach", "Template $name tidak ada: ${e.message}")
            }
        }
    }

    fun readBoard(screen: Bitmap): Array<Array<String?>> {
        val full = Mat()
        Utils.bitmapToMat(screen, full)
        val board = full.submat(Rect(tlX, tlY, brX - tlX, brY - tlY))
        val sw = board.cols() / 8
        val sh = board.rows() / 8

        val grid = Array(8) { arrayOfNulls<String>(8) }
        for (r in 0..7) {
            for (c in 0..7) {
                val sq = board.submat(Rect(c * sw, r * sh, sw, sh))
                val marginX = (sw * 0.15).toInt()
                val marginY = (sh * 0.15).toInt()
                val crop = sq.submat(Rect(marginX, marginY, sw - 2 * marginX, sh - 2 * marginY))
                grid[r][c] = classify(crop)
            }
        }
        return grid
    }

    private fun classify(sq: Mat): String? {
        if (templates.isEmpty()) return null
        val resized = Mat()
        Imgproc.resize(sq, resized, Size(64.0, 64.0))
        val gray = Mat()
        Imgproc.cvtColor(resized, gray, Imgproc.COLOR_RGBA2GRAY)
        val eSq = Mat()
        Imgproc.Canny(gray, eSq, 50.0, 150.0)

        var best: String? = null
        var bestScore = -1.0
        for ((name, tpl) in templates) {
            val tplGray = Mat()
            Imgproc.cvtColor(tpl, tplGray, Imgproc.COLOR_RGBA2GRAY)
            val eTpl = Mat()
            Imgproc.Canny(tplGray, eTpl, 50.0, 150.0)
            val res = Mat()
            Imgproc.matchTemplate(eSq, eTpl, res, Imgproc.TM_CCOEFF_NORMED)
            val s = Core.minMaxLoc(res).maxVal
            if (s > bestScore) { bestScore = s; best = name }
        }
        return if (bestScore > 0.52) best else null
    }
}
