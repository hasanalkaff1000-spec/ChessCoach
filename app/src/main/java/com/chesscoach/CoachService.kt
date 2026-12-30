package com.chesscoach

import android.app.*
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.*
import android.util.Log
import com.github.bhlangonijr.chesslib.Side
import kotlinx.coroutines.*

class CoachService : Service() {
    private lateinit var projection: MediaProjection
    private lateinit var virtual: VirtualDisplay
    private lateinit var reader: ImageReader
    private var job: Job? = null

    private var state: BoardState? = null
    private var engine: StockfishEngine? = null
    private var boardReader: BoardReader? = null
    private var lastFrame: Bitmap? = null
    private var rect: ConfigManager.BoardRect? = null
    private var userSide: String = "white"
    private var flipped: Boolean = false
    private var movetime: Int = 350

    private var lastFen: String? = null
    private var lastBest: String? = null

    private val frameListener = ImageReader.OnImageAvailableListener { ir ->
        val img = ir.acquireLatestImage() ?: return@OnImageAvailableListener
        try {
            val plane = img.planes[0]
            val bmp = Bitmap.createBitmap(img.width, img.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(plane.buffer)
            lastFrame = bmp
        } finally { img.close() }
    }

    override fun onStartCommand(intent: Intent?, f: Int, startId: Int): Int {
        startForeground(1, buildNotif())

        rect = ConfigManager.loadRect(this)
        if (rect == null) {
            Log.e("Coach", "Kalibrasi belum dilakukan")
            stopSelf(); return START_NOT_STICKY
        }
        userSide = ConfigManager.loadSide(this)
        flipped = userSide == "black"
        movetime = ConfigManager.loadMovetime(this)

        if (OverlayService.instance == null) {
            startService(Intent(this, OverlayService::class.java))
        }

        val code = intent?.getIntExtra("code", 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY

        val dm = resources.displayMetrics
        val mpm = getSystemService(MediaProjectionManager::class.java)
        projection = mpm.getMediaProjection(code, data)

        reader = ImageReader.newInstance(dm.widthPixels, dm.heightPixels,
            PixelFormat.RGBA_8888, 2)
        virtual = projection.createVirtualDisplay(
            "chess-cap", dm.widthPixels, dm.heightPixels, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface, null, Handler(Looper.getMainLooper())
        )
        reader.setOnImageAvailableListener(frameListener, Handler(Looper.getMainLooper()))

        boardReader = BoardReader(this, rect!!.tlX, rect!!.tlY, rect!!.brX, rect!!.brY, flipped)
        state = BoardState(flipped)

        val sfPath = StockfishInstaller.ensureInstalled(this).absolutePath
        engine = StockfishEngine().also { it.init(sfPath) }

        job = CoroutineScope(Dispatchers.Default).launch {
            while (isActive) {
                val bmp = lastFrame
                if (bmp == null) { delay(100); continue }
                try {
                    val grid = boardReader!!.readBoard(bmp)
                    state!!.syncFromGrid(grid)

                    val isWhiteTurn = state!!.board.sideToMove == Side.WHITE
                    val isUserTurn = (userSide == "white" && isWhiteTurn) ||
                                     (userSide == "black" && !isWhiteTurn)

                    if (isUserTurn) {
                        val fen = state!!.fen()
                        if (fen != lastFen || lastBest == null) {
                            val best = engine!!.bestMove(fen, movetime)
                            lastFen = fen
                            lastBest = best
                            if (best != null) drawArrow(best, rect!!)
                        }
                    } else {
                        OverlayService.clear()
                        lastFen = null
                        lastBest = null
                    }
                } catch (e: Exception) {
                    Log.e("Coach", "loop err", e)
                }
                delay(150)
            }
        }
        return START_STICKY
    }

    private fun drawArrow(move: String, r: ConfigManager.BoardRect) {
        val sw = (r.brX - r.tlX) / 8f
        val sh = (r.brY - r.tlY) / 8f
        fun sqXY(s: String): Pair<Float, Float> {
            val f = s[0] - 'a'
            val rk = s[1] - '1'
            val sc = if (flipped) 7 - f else f
            val sr = if (flipped) rk else 7 - rk
            return (r.tlX + sc * sw + sw / 2) to (r.tlY + sr * sh + sh / 2)
        }
        val (fx, fy) = sqXY(move.substring(0, 2))
        val (tx, ty) = sqXY(move.substring(2, 4))
        OverlayService.showArrow(fx.toInt(), fy.toInt(), tx.toInt(), ty.toInt())
    }

    private fun buildNotif(): Notification {
        val ch = "chess"
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(ch, "Chess", NotificationManager.IMPORTANCE_LOW))
        }
        return Notification.Builder(this, ch)
            .setContentTitle("Chess Coach aktif")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .build()
    }

    override fun onDestroy() {
        job?.cancel()
        try { virtual.release() } catch (_: Exception) {}
        try { projection.stop() } catch (_: Exception) {}
        engine?.close()
        stopService(Intent(this, OverlayService::class.java))
        super.onDestroy()
    }

    override fun onBind(i: Intent?): IBinder? = null
}
