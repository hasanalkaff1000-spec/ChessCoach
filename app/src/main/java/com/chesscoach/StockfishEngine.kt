package com.chesscoach

class StockfishEngine {
    data class Eval(val move: String?, val cp: Int, val mate: Int?, val depth: Int)

    private var handle: Long = 0
    private var ready = false

    fun init(path: String) {
        if (ready) return
        System.loadLibrary("stockfish_jni")
        handle = nativeInit(path)
        ready = handle != 0L
    }

    fun setSkill(level: Int) {
        if (ready) nativeSetSkill(handle, level.coerceIn(0, 20))
    }

    fun analyse(fen: String, movetimeMs: Int = 350): Eval {
        if (!ready) return Eval(null, 0, null, 0)
        val raw = nativeAnalyse(handle, fen, movetimeMs) ?: return Eval(null, 0, null, 0)
        val p = raw.split("|")
        val mv = p.getOrNull(0)?.takeIf { it.length >= 4 && it != "(none)" }
        val sc = p.getOrNull(1) ?: "0"
        val depth = p.getOrNull(2)?.toIntOrNull() ?: 0
        return if (sc.startsWith("M")) {
            Eval(mv, 0, sc.drop(1).toIntOrNull(), depth)
        } else {
            Eval(mv, sc.toIntOrNull() ?: 0, null, depth)
        }
    }

    fun bestMove(fen: String, movetimeMs: Int = 350): String? = analyse(fen, movetimeMs).move

    fun close() {
        if (handle != 0L) { nativeDestroy(handle); handle = 0; ready = false }
    }

    private external fun nativeInit(path: String): Long
    private external fun nativeSetSkill(h: Long, level: Int)
    private external fun nativeAnalyse(h: Long, fen: String, ms: Int): String?
    private external fun nativeDestroy(h: Long)
}
