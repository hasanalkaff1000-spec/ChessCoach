package com.chesscoach

import android.content.Intent
import android.os.Bundle
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityCoachModeBinding
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import kotlinx.coroutines.*
import java.util.Locale

class CoachModeActivity : AppCompatActivity() {
    private lateinit var b: ActivityCoachModeBinding

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityCoachModeBinding.inflate(layoutInflater)
        setContentView(b.root)

        intent.getStringExtra("moves")?.let { b.etMoves.setText(it) }

        b.sbSkill.max = 20
        b.sbSkill.progress = 12
        b.tvSkill.text = "Kekuatan Stockfish: 12/20"
        b.sbSkill.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                b.tvSkill.text = "Kekuatan Stockfish: $progress/20"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        b.btnAnalyze.setOnClickListener {
            val fen = b.etFen.text.toString().trim().ifBlank {
                "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1"
            }
            val tokens = extractTokens(b.etMoves.text.toString())
            if (tokens.isEmpty()) {
                b.tvResult.text = "Masukkan PGN / UCI / SAN, contoh: e2e4 e7e5 g1f3 b8c6"
                return@setOnClickListener
            }
            val skill = b.sbSkill.progress
            val movetime = 200 + skill * 15
            b.btnAnalyze.isEnabled = false
            b.tvResult.text = "Menganalisis ${tokens.size} langkah..."

            CoroutineScope(Dispatchers.Main).launch {
                val rep = withContext(Dispatchers.Default) { analyzeGame(fen, tokens, skill, movetime) }
                b.tvResult.text = rep
                b.btnAnalyze.isEnabled = true
            }
        }

        b.btnShare.setOnClickListener {
            val text = b.tvResult.text.toString()
            if (text.isNotBlank()) {
                val i = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                startActivity(Intent.createChooser(i, "Bagikan laporan"))
            }
        }
    }

    private fun extractTokens(input: String): List<String> {
        var text = input
        if (text.contains("[") && text.contains("]")) {
            text = text.replace(Regex("\\[[^\\]]*\\]"), " ")
            text = text.replace(Regex("\\{[^}]*\\}"), " ")
            text = text.replace(Regex("\\([^)]*\\)"), " ")
            text = text.replace(Regex("\\$\\d+"), " ")
            text = text.replace(Regex("\\d+\\.(\\.\\.)?"), " ")
            text = text.replace(Regex("(1-0|0-1|1/2-1/2|\\*)"), " ")
        }
        return text.split(Regex("\\s+"))
            .map { it.trim().trimEnd(',', ';') }
            .filter { it.isNotEmpty() && it != "..." }
    }

    private fun analyzeGame(fen: String, tokens: List<String>, skill: Int, movetime: Int): String {
        val sf = StockfishInstaller.ensureInstalled(this)
        val engine = StockfishEngine().also {
            it.init(sf.absolutePath)
            it.setSkill(skill)
        }
        val board = Board().also { it.loadFromFen(fen) }
        val resolved = mutableListOf<Pair<String, Move>>()
        val temp = Board().also { it.loadFromFen(fen) }
        val parseNotes = mutableListOf<String>()

        for (t in tokens) {
            val mv = resolveMove(temp, t)
            if (mv == null) {
                parseNotes.add("⚠️ Tidak bisa membaca langkah: $t")
            } else {
                resolved.add(t to mv)
                temp.doMove(mv)
            }
        }

        if (resolved.isEmpty()) {
            engine.close()
            return "Tidak ada langkah valid yang bisa dianalisis.\n" + parseNotes.joinToString("\n")
        }

        val sb = StringBuilder()
        sb.append("=== Analisis ===\n")
        sb.append("FEN awal: $fen\n")
        sb.append("Kekuatan Stockfish: $skill/20 | Waktu: $movetime ms\n")
        sb.append(detectGambit(resolved.map { it.second.toString() })).append("\n")
        sb.append("Total langkah terbaca: ${resolved.size}\n")
        if (parseNotes.isNotEmpty()) sb.append(parseNotes.joinToString("\n")).append("\n")
        sb.append("\n")

        var bestCount = 0
        var goodCount = 0
        var inaccCount = 0
        var mistakeCount = 0
        var blunderCount = 0

        for ((i, pair) in resolved.withIndex()) {
            val (token, mv) = pair
            val uci = mv.toString().lowercase(Locale.ROOT)
            val fenBefore = board.fen
            val evBefore = engine.analyse(fenBefore, movetime)
            val best = evBefore.move
            val isBest = best != null && best.equals(uci, true)

            board.doMove(mv)
            val evAfter = engine.analyse(board.fen, movetime)

            val loss = if (evBefore.mate != null || evAfter.mate != null) {
                if (isBest) 0 else 400
            } else {
                val before = evBefore.cp
                val afterMover = -evAfter.cp
                (before - afterMover).coerceIn(0, 2000)
            }

            val cls: String
            when {
                isBest -> { bestCount++; cls = "Best ✅" }
                loss >= 300 -> { blunderCount++; cls = "Blunder ❌" }
                loss >= 150 -> { mistakeCount++; cls = "Mistake ⚠️" }
                loss >= 60 -> { inaccCount++; cls = "Inaccuracy 🔸" }
                else -> { goodCount++; cls = "Good ✅" }
            }

            val moveNo = i / 2 + 1
            val side = if (i % 2 == 0) "W" else "B"
            sb.append("$moveNo.$side $token ($uci)  ${formatEval(evBefore)}  ->  $cls")
            if (!isBest && best != null) sb.append("   | Rekomendasi: $best")
            sb.append("\n")
            if (!isBest && loss > 0) {
                sb.append("     Kehilangan ±${String.format(Locale.US, "%.2f", loss / 100.0)} pion\n")
            }
        }

        val total = resolved.size.coerceAtLeast(1)
        sb.append("\n=== Ringkasan ===\n")
        sb.append("Best: $bestCount | Good: $goodCount | Inaccuracy: $inaccCount | Mistake: $mistakeCount | Blunder: $blunderCount\n")
        sb.append("Akurasi Best+Good: ${(bestCount + goodCount) * 100 / total}%\n")
        engine.close()
        return sb.toString()
    }

    private fun detectGambit(moves: List<String>): String {
        val lower = moves.map { it.lowercase(Locale.ROOT) }
        var best: Gambit? = null
        for (g in GambitDatabase.all) {
            val n = g.movesUci.size
            if (lower.size >= n) {
                val prefix = lower.take(n)
                val gPrefix = g.movesUci.map { it.lowercase(Locale.ROOT) }
                if (prefix == gPrefix) {
                    if (best == null || n > best.movesUci.size) best = g
                }
            }
        }
        return best?.let {
            "🎯 Gambit terdeteksi: ${it.name} (${if (it.side == "white") "Putih" else "Hitam"})"
        } ?: "Opening tidak terdeteksi di 50 gambit."
    }

    private fun formatEval(e: StockfishEngine.Eval): String {
        return if (e.mate != null) {
            "M${e.mate}"
        } else {
            String.format(Locale.US, "%+.2f", e.cp / 100.0)
        }
    }

    private fun resolveMove(board: Board, raw: String): Move? {
        val token = raw.trim().trimEnd(',', ';')
        if (token.isEmpty()) return null

        val lower = token.lowercase(Locale.ROOT)
        if (Regex("^[a-h][1-8][a-h][1-8][qrbn]?$").matches(lower)) {
            val from = sq(lower.substring(0, 2))
            val to = sq(lower.substring(2, 4))
            val promo = if (lower.length == 5) promoPiece(lower[4], board.sideToMove == Side.WHITE) else null
            val cand = if (promo != null) Move(from, to, promo) else Move(from, to)
            if (board.legalMoves().any { it.toString().equals(lower, true) }) return cand
        }

        var san = token.replace("+", "").replace("#", "").replace("!", "").replace("?", "")
        if (san.equals("O-O", true) || san.equals("0-0", true)) {
            val rank = if (board.sideToMove == Side.WHITE) "1" else "8"
            val from = sq("e$rank")
            val to = sq("g$rank")
            return board.legalMoves().firstOrNull { it.from == from && it.to == to }
        }
        if (san.equals("O-O-O", true) || san.equals("0-0-0", true)) {
            val rank = if (board.sideToMove == Side.WHITE) "1" else "8"
            val from = sq("e$rank")
            val to = sq("c$rank")
            return board.legalMoves().firstOrNull { it.from == from && it.to == to }
        }

        var promoChar: Char? = null
        val eqIdx = san.indexOf('=')
        if (eqIdx >= 0 && eqIdx + 1 < san.length) {
            promoChar = san[eqIdx + 1]
            san = san.substring(0, eqIdx)
        } else if (san.length >= 2 && san.last() in "QRBN" && san[san.length - 2].isDigit()) {
            promoChar = san.last()
            san = san.dropLast(1)
        }

        san = san.replace("x", "").replace("e.p.", "")
        val destMatch = Regex("([a-h][1-8])").findAll(san).lastOrNull() ?: return null
        val destSq = sq(destMatch.value)
        val prefix = san.substring(0, destMatch.range.first)

        val pieceType = when (prefix.firstOrNull()?.uppercaseChar()) {
            'K' -> 'K'; 'Q' -> 'Q'; 'R' -> 'R'; 'B' -> 'B'; 'N' -> 'N'
            else -> 'P'
        }
        val hint = prefix.drop(if (pieceType != 'P') 1 else 0).replace("-", "")
        val hintFile = hint.firstOrNull { it in 'a'..'h' }
        val hintRank = hint.firstOrNull { it in '1'..'8' }
        val promoWanted = promoChar?.let { promoPiece(it, board.sideToMove == Side.WHITE) }

        return board.legalMoves().firstOrNull { m ->
            val p = board.getPiece(m.from)
            val pc = pieceTypeChar(p)
            if (pc != pieceType) return@firstOrNull false
            if (m.to != destSq) return@firstOrNull false
            if (promoWanted != null && m.promotion != promoWanted) return@firstOrNull false
            val fromName = m.from.toString().lowercase(Locale.ROOT)
            if (fromName.length < 2) return@firstOrNull false
            if (hintFile != null && fromName[0] != hintFile) return@firstOrNull false
            if (hintRank != null && fromName[1] != hintRank) return@firstOrNull false
            true
        }
    }

    private fun pieceTypeChar(p: Piece): Char? {
        if (p == Piece.NONE) return null
        val n = p.name
        return when {
            n.endsWith("KING") -> 'K'
            n.endsWith("QUEEN") -> 'Q'
            n.endsWith("ROOK") -> 'R'
            n.endsWith("BISHOP") -> 'B'
            n.endsWith("KNIGHT") -> 'N'
            n.endsWith("PAWN") -> 'P'
            else -> null
        }
    }

    private fun sq(s: String): Square {
        val f = s[0] - 'a'
        val r = s[1] - '1'
        return Square.values()[r * 8 + f]
    }

    private fun promoPiece(c: Char, isWhite: Boolean): Piece {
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
