package com.chesscoach

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square

class BoardState(private val flipped: Boolean = false) {
    val board = Board()
    val moveHistoryUci = mutableListOf<String>()

    fun fen() = board.fen

    fun reset() {
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        moveHistoryUci.clear()
    }

    private fun pieceCode(p: Piece): String? {
        if (p == Piece.NONE) return null
        val n = p.name
        val isWhite = n.startsWith("WHITE_")
        val t = when {
            n.endsWith("PAWN") -> "P"
            n.endsWith("KNIGHT") -> "N"
            n.endsWith("BISHOP") -> "B"
            n.endsWith("ROOK") -> "R"
            n.endsWith("QUEEN") -> "Q"
            n.endsWith("KING") -> "K"
            else -> return null
        }
        return (if (isWhite) "w" else "b") + t
    }

    fun grid(): Array<Array<String?>> = Array(8) { r ->
        Array(8) { c ->
            val rank = if (flipped) r else 7 - r
            val file = if (flipped) 7 - c else c
            val sq = Square.values()[rank * 8 + file]
            pieceCode(board.getPiece(sq))
        }
    }

    fun syncFromGrid(g: Array<Array<String?>>): String? {
        if (gridEquals(grid(), g)) return null
        for (m in board.legalMoves()) {
            val test = board.clone()
            test.doMove(m)
            val tg = BoardState(flipped).apply { board.loadFromFen(test.fen) }.grid()
            if (gridEquals(tg, g)) {
                board.doMove(m)
                val uci = m.toString().lowercase()
                moveHistoryUci.add(uci)
                return uci
            }
        }
        return null
    }

    private fun gridEquals(a: Array<Array<String?>>, b: Array<Array<String?>>): Boolean {
        for (r in 0..7) for (c in 0..7) if (a[r][c] != b[r][c]) return false
        return true
    }
}
