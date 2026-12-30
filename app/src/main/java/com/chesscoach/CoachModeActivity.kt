package com.chesscoach

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityCoachModeBinding
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.*

class CoachModeActivity : AppCompatActivity() {
    private lateinit var b: ActivityCoachModeBinding

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityCoachModeBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnAnalyze.setOnClickListener {
            val fen = b.etFen.text.toString().trim().ifBlank {
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
            }
            val moves = b.etMoves.text.toString().split(Regex("\\s+"))
                .filter { it.isNotBlank() }
            if (moves.isEmpty()) {
                b.tvResult.text = "Masukkan gerakan UCI, misal: e2e4 e7e5 g1f3 b8c6"
                return@setOnClickListener
            }
            b.btnAnalyze.isEnabled = false
            b.tvResult.text = "Menganalisis ${moves.size} langkah..."

            CoroutineScope(Dispatchers.Main).launch {
                val rep = withContext(Dispatchers.Default) { analyzeGame(fen, moves) }
                b.tvResult.text = rep
                b.btnAnalyze.isEnabled = true
            }
        }
    }

    private fun analyzeGame(fen: String, moves: List<String>): String {
        val sf = StockfishInstaller.ensureInstalled(this)
        val engine = StockfishEngine().also { it.init(sf.absolutePath) }
        val board = Board().also { it.loadFromFen(fen) }
        val sb = StringBuilder()
        sb.append("=== Analisis ===\nFEN: $fen\nTotal: ${moves.size} langkah\n\n")

        var bestCount = 0
        var betterCount = 0

        for ((i, uci) in moves.withIndex()) {
            val fenBefore = board.fen
            val best = engine.bestMove(fenBefore, 400)
            val isBest = best == uci
            if (isBest) bestCount++ else betterCount++

            val moveNo = i / 2 + 1
            val side = if (i % 2 == 0) "W" else "B"
            val tag = if (isBest) "✓ Best" else "△ Lebih baik: $best"
            sb.append("$moveNo.$side  $uci   $tag\n")

            try {
                val from = sq(uci.substring(0, 2))
                val to = sq(uci.substring(2, 4))
                val promo = if (uci.length > 4) promoChar(uci[4], board.sideToMove == Side.WHITE) else null
                val mv = if (promo != null) Move(from, to, promo) else Move(from, to)
                board.doMove(mv)
            } catch (e: Exception) {
                sb.append("  ⚠️ Error: ${e.message}\n"); break
            }
        }

        val total = moves.size
        sb.append("\n=== Ringkasan ===\n")
        sb.append("Best : $bestCount\n")
        sb.append("Bisa lebih baik : $betterCount\n")
        sb.append("Akurasi : ${bestCount * 100 / total}%\n")
        engine.close()
        return sb.toString()
    }

    private fun sq(s: String): Square {
        val f = s[0] - 'a'
        val r = s[1] - '1'
        return Square.values()[r * 8 + f]
    }

    private fun promoChar(c: Char, isWhite: Boolean): Piece {
        val p = if (isWhite) "WHITE_" else "BLACK_"
        return when (c.uppercaseChar()) {
            'Q' -> Piece.valueOf("${p}QUEEN")
            'R' -> Piece.valueOf("${p}ROOK")
            'B' -> Piece.valueOf("${p}BISHOP")
            'N' -> Piece.valueOf("${p}KNIGHT")
            else -> Piece.valueOf("${p}QUEEN")
        }
    }
}
