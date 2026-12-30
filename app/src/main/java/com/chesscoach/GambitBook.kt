package com.chesscoach

object GambitBook {
    private val book: Map<String, String> = mapOf(
        "e2e4 e7e5" to "f2f4",
        "e2e4 e7e5 f2f4 e5f4" to "g1f3",
        "e2e4 e7e5 f2f4 e5f4 g1f3 g7g5" to "h2h4",
        "e2e4 e7e5 f2f4 e5f4 g1f3 g7g5 h2h4 g5g4" to "f3e5",
        "e2e4 e7e5 g1f3 b8c6" to "f1c4",
        "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5" to "b2b4",
        "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 b2b4 c5b4" to "c2c3",
        "e2e4 e7e5 g1f3 b8c6 d2d4 e5d4" to "c2c3",
        "e2e4 e7e5 b1c3 g8f6" to "f2f4",
        "e2e4 e7e5 g1f3 g8f6" to "f3e5",
        "e2e4 c7c5" to "d2d4",
        "e2e4 c7c5 d2d4 c5d4" to "c2c3",
        "e2e4 c7c5 b2b4" to "a2a3",
        "e2e4 e7e6" to "d2d4",
        "e2e4 c7c6" to "d2d4",
        "e2e4 d7d5" to "e4d5",
        "e2e4 g8f6" to "e4e5",
        "d2d4 d7d5" to "c2c4",
        "d2d4 d7d5 c2c4 d5c4" to "g1f3",
        "d2d4 d7d5 c2c4 e7e6" to "b1c3",
        "d2d4 d7d5 c2c4 c7c6" to "g1f3",
        "d2d4 d7d5 e2e4" to "d5e4",
        "d2d4 g8f6 c2c4 e7e5" to "d4e5",
        "d2d4 g8f6 c2c4 c7c5" to "d4d5",
        "d2d4 f7f5" to "e2e4",
        "d2d4 e7e5" to "d4e5",
        "e2e4 e7e5 g1f3 b8c6 f1c4 g8f6" to "f6e4",
        "e2e4 e7e5 g1f3 b8c6 f1b5 a7a6" to "a6b5",
        "e2e4 e7e5 g1f3 b8c6 f1b5 f7f5" to "f5e4",
        "e2e4 e7e5 g1f3 b8c6 c2c3 d7d5" to "d5e4",
        "e2e4 e7e5 g1f3 g8f6 f3e5 b8c6" to "c6e5",
        "e2e4 e7e5 f2f4 d7d5" to "d5e4",
        "e2e4 e7e5 b1c3 g8f6" to "f6e4",
        "e2e4 e7e5 g1f3 d7d5" to "d5e4",
        "e2e4 d7d6 d2d4 f7f5" to "f5e4",
        "d2d4 d7d5 c2c4 e7e5" to "e5e5",
        "d2d4 g8f6 c2c4 c7c5" to "c5c5",
        "d2d4 g8f6 c2c4 c7c5 d4d5 b7b5" to "b5c4",
        "d2d4 e7e5" to "e5e5",
        "d2d4 f7f5" to "f5f5",
        "c2c4 e7e5" to "e5e5"
    )
    private fun normalize(line: String): String =
        line.trim().lowercase().replace(Regex("\\s+"), " ")

    fun recommend(historyUci: List<String>, activeGambitId: Int): String? {
        if (historyUci.isEmpty()) return null
        if (activeGambitId > 0) {
            val g = GambitDatabase.all.firstOrNull { it.id == activeGambitId }
            if (g != null) {
                val h = historyUci.map { it.lowercase() }
                val gMoves = g.movesUci.map { it.lowercase() }
                if (h.size < gMoves.size && h == gMoves.take(h.size)) return gMoves[h.size]
            }
        }
        val norm = normalize(historyUci.joinToString(" "))
        if (book.containsKey(norm)) return book[norm]
        val tokens = norm.split(" ")
        for (i in tokens.size - 1 downTo 1) {
            val prefix = tokens.take(i).joinToString(" ")
            if (book.containsKey(prefix)) return book[prefix]
        }
        return null
    }

    fun initialMove(whiteToMove: Boolean, activeGambitId: Int): String? {
        if (activeGambitId > 0) {
            val g = GambitDatabase.all.firstOrNull { it.id == activeGambitId }
            val first = g?.movesUci?.firstOrNull()
            if (first != null && (g.side == "white") == whiteToMove) return first
        }
        return if (whiteToMove) "e2e4" else "e7e5"
    }
}
