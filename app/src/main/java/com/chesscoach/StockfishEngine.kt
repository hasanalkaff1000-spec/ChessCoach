package com.chesscoach

class StockfishEngine {
    private var handle: Long = 0
    private var ready = false

    fun init(path: String) {
        if (ready) return
        System.loadLibrary("stockfish_jni")
        handle = nativeInit(path)
        ready = handle != 0L
    }

    fun bestMove(fen: String, movetimeMs: Int = 350): String? {
        if (!ready) return null
        return nativeAnalyse(handle, fen, movetimeMs)
    }

    fun close() {
        if (handle != 0L) { nativeDestroy(handle); handle = 0; ready = false }
    }

    private external fun nativeInit(path: String): Long
    private external fun nativeAnalyse(h: Long, fen: String, ms: Int): String?
    private external fun nativeDestroy(h: Long)
}
