package com.chesscoach

import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.chesscoach.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var b: ActivityMainBinding

    private val captureLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == RESULT_OK && res.data != null) {
            startForegroundService(Intent(this, CoachService::class.java).apply {
                putExtra("code", res.resultCode)
                putExtra("data", res.data)
            })
            b.tvStatus.text = "✅ Berjalan (kamu: ${ConfigManager.loadSide(this)})"
        }
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnOverlay.setOnClickListener {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")))
        }
        b.btnCalibrate.setOnClickListener {
            startActivity(Intent(this, CalibrationActivity::class.java))
        }
        b.btnCoachMode.setOnClickListener {
            startActivity(Intent(this, CoachModeActivity::class.java))
        }
        b.btnGambitTrainer.setOnClickListener {
            startActivity(Intent(this, GambitTrainerActivity::class.java))
        }
        b.btnStart.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                b.tvStatus.text = "⚠️ Aktifkan izin Overlay dulu"
                return@setOnClickListener
            }
            if (ConfigManager.loadRect(this) == null) {
                b.tvStatus.text = "⚠️ Kalibrasi papan dulu"
                return@setOnClickListener
            }
            val mpm = getSystemService(MediaProjectionManager::class.java)
            captureLauncher.launch(mpm.createScreenCaptureIntent())
        }
        b.btnStop.setOnClickListener {
            stopService(Intent(this, CoachService::class.java))
            b.tvStatus.text = "⏹ Berhenti"
        }

        val side = ConfigManager.loadSide(this)
        b.rgSide.check(if (side == "white") R.id.rbWhite else R.id.rbBlack)
        b.rgSide.setOnCheckedChangeListener { _, id ->
            ConfigManager.saveSide(this, if (id == R.id.rbWhite) "white" else "black")
        }
    }

    override fun onResume() {
        super.onResume()
        b.tvCalib.text = ConfigManager.loadRect(this)?.toString() ?: "Belum dikalibrasi"
        val gid = ConfigManager.loadActiveGambit(this)
        val gname = GambitDatabase.all.firstOrNull { it.id == gid }?.name
        b.tvActiveGambit.text = if (gid == 0) "Gambit Overlay: Auto"
        else "Gambit Overlay: ${gname ?: "#$gid"}"
    }
}
