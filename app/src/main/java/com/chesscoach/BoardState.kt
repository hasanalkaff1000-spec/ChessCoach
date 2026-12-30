package com.chesscoach

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

class BoardState(private val flipped: Boolean = false) {
    val board = Board()

    fun fen() = board.fen

    private fun pieceCode(p: Piece): String? {
        if (p == Piece.NONE) return null
        val isWhite = p.value.startsWith("WHITE_")
        val t = when {
            p.value.endsWith("PAWN") -> "P"
            p.value.endsWith("KNIGHT") -> "N"
            p.value.endsWith("BISHOP") -> "B"
            p.value.endsWith("ROOK") -> "R"
            p.value.endsWith("QUEEN") -> "Q"
            p.value.endsWith("KING") -> "K"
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
                return m.toString()
            }
        }
        return null
    }

    private fun gridEquals(a: Array<Array<String?>>, b: Array<Array<String?>>): Boolean {
        for (r in 0..7) for (c in 0..7) if (a[r][c] != b[r][c]) return false
        return true
    }
}
