package com.chesscoach

import android.content.Context
import java.io.File

object StockfishInstaller {
    fun ensureInstalled(ctx: Context): File {
        val nativeLib = File(ctx.applicationInfo.nativeLibraryDir, "libstockfish.so")
        if (nativeLib.exists() && nativeLib.length() > 100_000) {
            nativeLib.setExecutable(true, false)
            return nativeLib
        }
        val target = File(ctx.filesDir, "stockfish")
        if (target.exists() && target.length() > 100_000) {
            target.setExecutable(true, false)
            return target
        }
        ctx.assets.open("stockfish/arm64").use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        target.setExecutable(true, false)
        return target
    }
}
