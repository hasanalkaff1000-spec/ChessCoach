package com.chesscoach

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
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
    @Volatile private var lastFrame: Bitmap? = null
    private var rect: ConfigManager.BoardRect? = null
    private var userSide: String = "white"
    private var flipped: Boolean = false
    private var movetime: Int = 350
    private var activeGambitId: Int = 0

    private var lastFen: String? = null
    private var lastBest: String? = null

    private val frameListener = ImageReader.OnImageAvailableListener { ir ->
        val img = ir.acquireLatestImage() ?: return@OnImageAvailableListener
        try {
            val plane = img.planes[0]
            val bmp = Bitmap.createBitmap(img.width, img.height, Bitmap.Config.ARGB_8888)
            bmp.copyPixelsFromBuffer(plane.buffer)
            lastFrame = bmp
        } catch (e: Exception) {
            Log.e("Coach", "frame err", e)
        } finally { img.close() }
    }

    override fun onStartCommand(intent: Intent?, f: Int, startId: Int): Int {
        val notification = buildNotif()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
        } else {
            startForeground(1, notification)
        }

        rect = ConfigManager.loadRect(this)
        if (rect == null) {
            Log.e("Coach", "Kalibrasi belum dilakukan")
            stopSelf(); return START_NOT_STICKY
        }
        userSide = ConfigManager.loadSide(this)
        flipped = userSide == "black"
        movetime = ConfigManager.loadMovetime(this)
        activeGambitId = ConfigManager.loadActiveGambit(this)

        startService(Intent(this, OverlayService::class.java))

        val code = intent?.getIntExtra("code", 0) ?: 0
        val data = intent?.getParcelableExtra<Intent>("data") ?: return START_NOT_STICKY

        val dm = resources.displayMetrics
        val mpm = getSystemService(MediaProjectionManager::class.java)
        projection = mpm.getMediaProjection(code, data)
        if (projection == null) {
            stopSelf(); return START_NOT_STICKY
        }

        projection.registerCallback(object : MediaProjection.Callback() {
            override fun onStop() { Log.d("Coach", "MediaProjection stopped") }
        }, Handler(Looper.getMainLooper()))

        reader = ImageReader.newInstance(dm.widthPixels, dm.heightPixels,
            PixelFormat.RGBA_8888, 2)
        virtual = projection.createVirtualDisplay(
            "chess-cap", dm.widthPixels, dm.heightPixels, dm.densityDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface, null, Handler(Looper.getMainLooper())
        )
        reader.setOnImageAvailableListener(frameListener, Handler(Looper.getMainLooper()))

        job = CoroutineScope(Dispatchers.Default).launch {
            delay(500) // tunggu OverlayService siap
            try {
                boardReader = BoardReader(this@CoachService, rect!!.tlX, rect!!.tlY, rect!!.brX, rect!!.brY, flipped)
            } catch (e: Exception) {
                Log.e("Coach", "BoardReader init err", e)
            }
            try {
                val sfPath = StockfishInstaller.ensureInstalled(this@CoachService).absolutePath
                engine = StockfishEngine().also { it.init(sfPath) }
            } catch (e: Exception) {
                Log.e("Coach", "Stockfish init err", e)
            }
            state = BoardState(flipped)

            // Panah tes awal langsung digambar biar kelihatan overlay aktif
            val initMv = if (userSide == "white") "e2e4" else "e7e5"
            drawArrow(initMv, rect!!)
            lastBest = initMv

            while (isActive) {
                val bmp = lastFrame
                if (bmp == null) { delay(150); continue }

                try {
                    if (isMostlyBlackInRect(bmp, rect!!)) {
                        OverlayService.clear()
                        OverlayService.showWarning("Layar hitam terdeteksi (FLAG_SECURE). Pakai Chess.com Web / Mirror.")
                        delay(500)
                        continue
                    } else {
                        OverlayService.showWarning(null)
                    }

                    if (boardReader != null) {
                        val grid = boardReader!!.readBoard(bmp)
                        state!!.syncFromGrid(grid)
                    }

                    val isWhiteTurn = state!!.board.sideToMove == Side.WHITE
                    val isUserTurn = (userSide == "white" && isWhiteTurn) ||
                                     (userSide == "black" && !isWhiteTurn)

                    if (isUserTurn) {
                        val history = state!!.moveHistoryUci
                        var recommended = GambitBook.recommend(history, activeGambitId)
                        if (recommended == null && history.isEmpty()) {
                            recommended = GambitBook.initialMove(isWhiteTurn, activeGambitId)
                        }
                        val recCandidate = recommended
                        if (recCandidate != null && state!!.board.legalMoves().none {
                                it.toString().lowercase() == recCandidate.lowercase()
                            }) {
                            recommended = null
                        }

                        if (recommended != null) {
                            if (lastBest != recommended) {
                                lastBest = recommended
                                drawArrow(recommended, rect!!)
                            }
                        } else if (engine != null) {
                            val fen = state!!.fen()
                            if (fen != lastFen || lastBest == null) {
                                val best = engine!!.bestMove(fen, movetime)
                                lastFen = fen
                                if (best != null) {
                                    lastBest = best
                                    drawArrow(best, rect!!)
                                }
                            }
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

    private fun isMostlyBlackInRect(bmp: Bitmap, r: ConfigManager.BoardRect): Boolean {
        val x0 = r.tlX.coerceIn(0, bmp.width - 1)
        val y0 = r.tlY.coerceIn(0, bmp.height - 1)
        val x1 = r.brX.coerceIn(x0 + 1, bmp.width)
        val y1 = r.brY.coerceIn(y0 + 1, bmp.height)
        var dark = 0; var total = 0
        val stepX = ((x1 - x0) / 30).coerceAtLeast(1)
        val stepY = ((y1 - y0) / 30).coerceAtLeast(1)
        var y = y0
        while (y < y1) {
            var x = x0
            while (x < x1) {
                val c = bmp.getPixel(x, y)
                val rr = (c shr 16) and 0xFF
                val gg = (c shr 8) and 0xFF
                val bb = c and 0xFF
                if (rr < 12 && gg < 12 && bb < 12) dark++
                total++
                x += stepX
            }
            y += stepY
        }
        return total > 0 && dark * 100 / total > 85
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
