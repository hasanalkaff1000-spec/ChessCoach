package com.chesscoach

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.*
import org.opencv.imgproc.Imgproc
import java.io.File

class BoardReader(
    private val ctx: Context,
    private val tlX: Int, private val tlY: Int,
    private val brX: Int, private val brY: Int,
    private val flipped: Boolean = false
) {
    private val edgeTemplates = mutableMapOf<String, Mat>()

    init {
        if (!OpenCVLoader.initDebug()) {
            Log.e("Coach", "OpenCV init gagal")
        }
        val names = listOf("wK","wQ","wR","wB","wN","wP","bK","bQ","bR","bB","bN","bP")
        val dir = File(ctx.filesDir, "templates")

        for (name in names) {
            try {
                val bmp: Bitmap? = when {
                    File(dir, "$name.png").exists() ->
                        BitmapFactory.decodeFile(File(dir, "$name.png").absolutePath)
                    else -> ctx.assets.open("templates/$name.png").use {
                        BitmapFactory.decodeStream(it)
                    }
                }
                if (bmp != null) {
                    val m = Mat()
                    Utils.bitmapToMat(bmp, m)
                    val gray = Mat()
                    Imgproc.cvtColor(m, gray, Imgproc.COLOR_RGBA2GRAY)
                    val resized = Mat()
                    Imgproc.resize(gray, resized, Size(64.0, 64.0))
                    val edge = Mat()
                    Imgproc.Canny(resized, edge, 50.0, 150.0)
                    edgeTemplates[name] = edge
                }
            } catch (e: Exception) {
                Log.w("Coach", "Template $name tidak ada: ${e.message}")
            }
        }
        Log.d("Coach", "Template loaded: ${edgeTemplates.size}/12")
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
                val mx = (sw * 0.15).toInt()
                val my = (sh * 0.15).toInt()
                val crop = sq.submat(Rect(mx, my, sw - 2 * mx, sh - 2 * my))
                grid[r][c] = classify(crop)
            }
        }
        return grid
    }

    private fun classify(sq: Mat): String? {
        if (edgeTemplates.isEmpty()) return null

        val gray = Mat()
        Imgproc.cvtColor(sq, gray, Imgproc.COLOR_RGBA2GRAY)
        val resized = Mat()
        Imgproc.resize(gray, resized, Size(64.0, 64.0))
        val eSq = Mat()
        Imgproc.Canny(resized, eSq, 50.0, 150.0)

        if (Core.countNonZero(eSq) < 100) return null

        var best: String? = null
        var bestScore = -1.0
        val res = Mat()
        for ((name, eTpl) in edgeTemplates) {
            Imgproc.matchTemplate(eSq, eTpl, res, Imgproc.TM_CCOEFF_NORMED)
            val s = Core.minMaxLoc(res).maxVal
            if (s > bestScore) { bestScore = s; best = name }
        }
        return if (bestScore > 0.50) best else null
    }
}
