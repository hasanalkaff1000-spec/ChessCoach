package com.chesscoach

object GambitBook {
    private val book: Map<String, String> = mapOf(
        // === PUTIH: 1.e4 ===
        "e2e4 e7e5" to "f2f4",                    // King's Gambit
        "e2e4 e7e5 f2f4 e5f4" to "g1f3",          // KGA 3.Nf3
        "e2e4 e7e5 f2f4 e5f4 g1f3 g7g5" to "h2h4",
        "e2e4 e7e5 f2f4 e5f4 g1f3 g7g5 h2h4 g5g4" to "f3e5",
        "e2e4 e7e5 f2f4 e5f4 f1c4" to "d7d5",     // Bishop's Gambit (lawan d5)
        "e2e4 e7e5 f2f4 d7d5" to "e4d5",          // Falkbeer diterima
        "e2e4 e7e5 g1f3 b8c6" to "f1c4",          // Italian / Evans
        "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5" to "b2b4",// Evans Gambit
        "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 b2b4 c5b4" to "c2c3",
        "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 b2b4 c5b4 c2c3 b4c3" to "d2d4",
        "e2e4 e7e5 g1f3 b8c6 d2d4 e5d4" to "c2c3",// Goring/Danish
        "e2e4 e7e5 g1f3 b8c6 d2d4 e5d4 c2c3 d4c3" to "b1c3",
        "e2e4 e7e5 b1c3 g8f6" to "f2f4",          // Vienna Gambit
        "e2e4 e7e5 g1f3 g8f6" to "f3e5",          // Petrov / Cochrane
        "e2e4 e7e5 g1f3 g8f6 f3e5 d7d6" to "e5f7",
        "e2e4 e7e5 g1f3 f7f5" to "f1c4",          // Latvian response
        "e2e4 c7c5" to "d2d4",                    // Sicilian -> Smith-Morra
        "e2e4 c7c5 d2d4 c5d4" to "c2c3",
        "e2e4 c7c5 d2d4 c5d4 c2c3 d4c3" to "b1c3",
        "e2e4 c7c5 b2b4" to "c5b4",               // Sicilian Wing Gambit
        "e2e4 c7c5 b2b4 c5b4" to "a2a3",
        "e2e4 e7e6" to "d2d4",
        "e2e4 c7c6" to "d2d4",
        "e2e4 d7d5" to "e4d5",                    // Icelandic Gambit
        "e2e4 d7d5 e4d5 g8f6" to "c2c4",
        "e2e4 d7d5 e4d5 d8d5" to "b1c3",
        "e2e4 g8f6" to "e4e5",
        "e2e4 d7d6" to "d2d4",
        "e2e4 g7g6" to "d2d4",
        "e2e4 b7b6" to "d2d4",

        // === PUTIH: 1.d4 ===
        "d2d4 d7d5" to "c2c4",                    // Queen's Gambit
        "d2d4 d7d5 c2c4 d5c4" to "g1f3",          // QGA
        "d2d4 d7d5 c2c4 e7e6" to "b1c3",          // QGD
        "d2d4 d7d5 c2c4 c7c6" to "g1f3",          // Slav
        "d2d4 d7d5 e2e4" to "d5e4",               // Blackmar-Diemer
        "d2d4 d7d5 e2e4 d5e4 f2f3" to "e4f3",
        "d2d4 d7d5 e2e4 d5e4 f2f3 e4f3 g1f3",
        "d2d4 g8f6 c2c4 e7e5" to "d4e5",          // Budapest
        "d2d4 g8f6 c2c4 e7e5 d4e5 f6g4" to "g1f3",
        "d2d4 g8f6 c2c4 e7e6" to "g1f3",
        "d2d4 g8f6 c2c4 c7c5" to "d4d5",          // Benko / Blumenfeld
        "d2d4 g8f6 c2c4 c7c5 d4d5 b7b5" to "c4b5",
        "d2d4 g8f6 c2c4 c7c5 d4d5 b7b5 c4b5 a7a6" to "b5a6",
        "d2d4 f7f5" to "e2e4",                    // Staunton Gambit
        "d2d4 e7e5" to "d4e5",                    // Englund Gambit
        "d2d4 e7e5 d4e5 b8c6" to "g1f3",

        // === PUTIH: 1.Nf3 / 1.f4 ===
        "g1f3 d7d5" to "e2e4",                    // Tennison
        "g1f3 d7d5 e2e4 d5e4" to "f3g5",
        "f2f4 e7e5" to "f4e5",                    // From's Gambit response

        // === HITAM vs 1.e4 ===
        "e2e4 e7e5" to "e7e5",
        "e2e4 e7e5 g1f3 b8c6 f1c4 g8f6" to "f6e4",// Two Knights / Traxler
        "e2e4 e7e5 g1f3 b8c6 f1c4 g8f6 f3g5 f8c5" to "g5f7",
        "e2e4 e7e5 g1f3 b8c6 f1b5 a7a6" to "a6b5",// Ruy Lopez response
        "e2e4 e7e5 g1f3 b8c6 f1b5 f7f5" to "f5e4",// Schliemann
        "e2e4 e7e5 g1f3 b8c6 f1b5 a7a6 b5a4 g8f6" to "f6e4",
        "e2e4 e7e5 g1f3 b8c6 c2c3 d7d5" to "d5e4",// Ponziani countergambit
        "e2e4 e7e5 g1f3 g8f6 f3e5 b8c6" to "c6e5",// Stafford
        "e2e4 e7e5 g1f3 g8f6 f3e5 b8c6 e5c6 d7c6",
        "e2e4 e7e5 f2f4 d7d5" to "d5e4",          // Falkbeer
        "e2e4 e7e5 b1c3 g8f6" to "f6e4",
        "e2e4 e7e5 g1f3 f7f5" to "f5e4",          // Latvian
        "e2e4 e7e5 g1f3 f7f5 f1c4 f5e4 f3e5 d7d5",
        "e2e4 e7e5 g1f3 d7d5" to "d5e4",          // Elephant
        "e2e4 c7c5" to "c5c5",
        "e2e4 c7c5 d2d4 c5d4 c2c3" to "d4c3",
        "e2e4 c7c5 d2d4 c5d4 g1f3" to "d4d3",
        "e2e4 e7e6" to "e6e6",
        "e2e4 c7c6" to "c6c6",
        "e2e4 d7d6" to "d6d6",
        "e2e4 d7d6 d2d4 f7f5" to "f5e4",          // Philidor countergambit
        "e2e4 d7d5" to "d5e4",                    // Icelandic
        "e2e4 d7d5 e4d5 g8f6 c2c4 e7e6",
        "e2e4 g8f6" to "f6e4",
        "e2e4 g8f6 e4e5 d7d6" to "d6e5",

        // === HITAM vs 1.d4 ===
        "d2d4 d7d5" to "d7d5",
        "d2d4 d7d5 c2c4 d5c4" to "c4c4",          // QGA
        "d2d4 d7d5 c2c4 e7e6" to "e6e6",          // QGD
        "d2d4 d7d5 c2c4 c7c6" to "c6c6",          // Slav
        "d2d4 d7d5 c2c4 e7e5" to "e5e5",          // Albin Countergambit
        "d2d4 d7d5 c2c4 e7e5 d4e5 d5d4" to "g1f3",
        "d2d4 g8f6" to "g8f6",
        "d2d4 g8f6 c2c4 e7e5" to "e5e5",          // Budapest
        "d2d4 g8f6 c2c4 e7e5 d4e5 f6g4" to "g4e5",
        "d2d4 g8f6 c2c4 c7c5" to "c5c5",          // Benko/Blumenfeld
        "d2d4 g8f6 c2c4 c7c5 d4d5 b7b5" to "b5c4",
        "d2d4 g8f6 c2c4 c7c5 d4d5 b7b5 c4b5 a7a6",
        "d2d4 g8f6 c2c4 e7e6" to "e6e6",
        "d2d4 g8f6 c2c4 e7e6 g1f3 c7c5" to "c5c5",
        "d2d4 g8f6 c2c4 e7e6 g1f3 c7c5 d4d5 b7b5",
        "d2d4 e7e5" to "e5e5",                    // Englund
        "d2d4 e7e5 d4e5 b8c6" to "c6c6",
        "d2d4 f7f5" to "f5f5",                    // Dutch/Staunton

        // === HITAM vs 1.Nf3 / 1.f4 / 1.c4 ===
        "g1f3 d7d5" to "d5d5",
        "f2f4 e7e5" to "e5e5",                    // From's Gambit
        "c2c4 e7e5" to "e5e5",
        "c2c4 g8f6" to "g8f6",
        "c2c4 c7c5" to "c5c5"
    )

    private fun normalize(line: String): String =
        line.trim().lowercase().replace(Regex("\\s+"), " ")

    /**
     * Cari langkah rekomendasi dari riwayat UCI.
     * activeGambitId = 0 → mode auto (gambit apa pun di book).
     */
    fun recommend(historyUci: List<String>, activeGambitId: Int): String? {
        if (historyUci.isEmpty()) {
            // Initial move based on side? Caller handles side; default white e2e4 / black e7e5 or d7d5
            return null
        }
        val norm = normalize(historyUci.joinToString(" "))
        if (book.containsKey(norm)) return book[norm]

        // Coba prefix terpanjang (kalau history lebih panjang dari line book)
        val tokens = norm.split(" ")
        for (i in tokens.size - 1 downTo 1) {
            val prefix = tokens.take(i).joinToString(" ")
            if (book.containsKey(prefix)) {
                // Pastikan hanya pakai kalau ini giliran kita dan book move belum dimainkan
                return book[prefix]
            }
        }
        return null
    }

    fun initialMove(whiteToMove: Boolean, activeGambitId: Int): String? {
        val active = GambitDatabase.all.firstOrNull { it.id == activeGambitId }
        if (active != null) {
            val first = active.movesUci.firstOrNull()
            if (first != null) {
                val isWhiteMove = first[0] in 'a'..'h' && (first[1] - '1') % 2 == 0
                // Cek warna berdasarkan bidak awal: e2/e7/d2/d7/f2/f7/c2/c7/g1/b1/a2/h2
                val isWhite = first[1] in listOf('2','4') || first in listOf("g1f3","b1c3")
                if (isWhite == whiteToMove) return first
            }
        }
        return if (whiteToMove) "e2e4" else "e7e5"
    }
}
