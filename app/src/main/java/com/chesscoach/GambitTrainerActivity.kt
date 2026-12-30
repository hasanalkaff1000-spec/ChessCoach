package com.chesscoach

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityGambitTrainerBinding

class GambitTrainerActivity : AppCompatActivity() {
    private lateinit var b: ActivityGambitTrainerBinding
    private var current: Gambit? = null
    private var step = 0

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityGambitTrainerBinding.inflate(layoutInflater)
        setContentView(b.root)

        val list = GambitDatabase.all
        val names = list.map { "${it.id}. ${it.name} (${if (it.side == "white") "Putih" else "Hitam"})" }
        b.spGambit.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
        b.spGambit.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, pos: Int, id: Long) {
                current = list.getOrNull(pos)
                step = 0
                render()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        b.btnNextStep.setOnClickListener {
            val g = current ?: return@setOnClickListener
            if (step < g.movesUci.size) step++
            render()
        }
        b.btnResetGambit.setOnClickListener { step = 0; render() }
        b.btnShowAll.setOnClickListener {
            val g = current ?: return@setOnClickListener
            step = g.movesUci.size
            render()
        }
        b.btnAnalyzeGambit.setOnClickListener {
            val g = current ?: return@setOnClickListener
            startActivity(Intent(this, CoachModeActivity::class.java).apply {
                putExtra("moves", g.movesUci.joinToString(" "))
            })
        }
        b.btnUseOverlay.setOnClickListener {
            val g = current ?: return@setOnClickListener
            ConfigManager.saveActiveGambit(this, g.id)
            ConfigManager.saveSide(this, g.side)
            Toast.makeText(this, "Gambit ${g.name} aktif di Overlay (${g.side})", Toast.LENGTH_LONG).show()
            b.tvActiveStatus.text = "Overlay memakai: ${g.name}"
        }
        b.btnAutoOverlay.setOnClickListener {
            ConfigManager.saveActiveGambit(this, 0)
            Toast.makeText(this, "Overlay kembali ke mode Auto Gambit Book", Toast.LENGTH_SHORT).show()
            b.tvActiveStatus.text = "Overlay memakai: Auto (semua gambit book)"
        }
        val curId = ConfigManager.loadActiveGambit(this)
        b.tvActiveStatus.text = if (curId == 0) {
            "Overlay memakai: Auto (semua gambit book)"
        } else {
            val g = list.firstOrNull { it.id == curId }
            "Overlay memakai: ${g?.name ?: "Gambit #$curId"}"
        }
    }

    private fun render() {
        val g = current ?: return
        b.tvGambitInfo.text = "${g.name} • ${if (g.side == "white") "Putih" else "Hitam"}\n${g.idea}"
        b.tvGambitMoves.text = "Urutan: ${g.movesSan}"
        val shown = g.movesUci.take(step).joinToString(" ")
        val next = g.movesUci.getOrNull(step)
        b.tvGambitStep.text = if (next == null) {
            "✅ Selesai. Semua ${g.movesUci.size} langkah gambit sudah ditampilkan.\nUCI: ${g.movesUci.joinToString(" ")}"
        } else {
            "Langkah ${step + 1}/${g.movesUci.size}\nBerikutnya: $next\nSudah tampil: ${if (shown.isEmpty()) "-" else shown}"
        }
    }
}
