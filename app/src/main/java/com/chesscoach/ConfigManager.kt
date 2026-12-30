package com.chesscoach

import android.content.Context

object ConfigManager {
    private const val PREFS = "chesscoach"
    private const val K_TLX = "tlx"
    private const val K_TLY = "tly"
    private const val K_BRX = "brx"
    private const val K_BRY = "bry"
    private const val K_SIDE = "side"
    private const val K_MT = "movetime"
    private const val K_GAMBIT = "active_gambit"

    data class BoardRect(val tlX: Int, val tlY: Int, val brX: Int, val brY: Int) {
        override fun toString() = "($tlX,$tlY)→($brX,$brY)"
    }

    fun saveRect(ctx: Context, r: BoardRect) {
        ctx.getSharedPreferences(PREFS, 0).edit()
            .putInt(K_TLX, r.tlX).putInt(K_TLY, r.tlY)
            .putInt(K_BRX, r.brX).putInt(K_BRY, r.brY).apply()
    }

    fun loadRect(ctx: Context): BoardRect? {
        val p = ctx.getSharedPreferences(PREFS, 0)
        if (!p.contains(K_TLX)) return null
        return BoardRect(p.getInt(K_TLX, 0), p.getInt(K_TLY, 0), p.getInt(K_BRX, 0), p.getInt(K_BRY, 0))
    }

    fun saveSide(ctx: Context, s: String) =
        ctx.getSharedPreferences(PREFS, 0).edit().putString(K_SIDE, s).apply()

    fun loadSide(ctx: Context): String =
        ctx.getSharedPreferences(PREFS, 0).getString(K_SIDE, "white") ?: "white"

    fun loadMovetime(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, 0).getInt(K_MT, 350)

    fun saveActiveGambit(ctx: Context, id: Int) =
        ctx.getSharedPreferences(PREFS, 0).edit().putInt(K_GAMBIT, id).apply()

    fun loadActiveGambit(ctx: Context): Int =
        ctx.getSharedPreferences(PREFS, 0).getInt(K_GAMBIT, 0)
}
