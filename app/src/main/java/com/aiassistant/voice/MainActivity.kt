package com.aiassistant.voice

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var running = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(8, 15, 35)
        window.navigationBarColor = android.graphics.Color.rgb(8, 15, 35)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 56, 32, 32)
            setBackgroundColor(android.graphics.Color.rgb(8, 15, 35))
        }
        val title = TextView(this).apply {
            text = "AI Assistant"
            textSize = 30f
            setTextColor(android.graphics.Color.WHITE)
        }
        val subtitle = TextView(this).apply {
            text = "Asisten suara pribadi"
            textSize = 16f
            setTextColor(0xFF9CB4D8.toInt())
        }
        status = TextView(this).apply {
            text = "Tekan MULAI, lalu ucapkan: Hey AI Assistant"
            textSize = 17f
            setTextColor(android.graphics.Color.WHITE)
            setPadding(0, 48, 0, 48)
        }
        val toggle = Button(this).apply {
            text = "MULAI MENDENGARKAN"
            setOnClickListener {
                if (!hasAudioPermission()) {
                    requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO), 10)
                } else {
                    running = !running
                    val action = if (running) VoiceAssistantService.ACTION_START else VoiceAssistantService.ACTION_STOP
                    val intent = Intent(this@MainActivity, VoiceAssistantService::class.java).setAction(action)
                    if (running) startForegroundService(intent) else startService(intent)
                    text = if (running) "HENTIKAN" else "MULAI MENDENGARKAN"
                    status.text = if (running) "Mendengarkan kata pemicu: Hey AI Assistant" else "Asisten dihentikan"
                }
            }
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(toggle)
        val help = TextView(this).apply {
            text = "\nContoh: “Hey AI Assistant, buka YouTube” atau “Hey AI Assistant, putarkan video komedi di YouTube”.\n\nCatatan: layanan mikrofon menampilkan notifikasi permanen selama aktif. Ketersediaan pengenalan suara bergantung pada layanan speech di perangkat."
            textSize = 14f
            setTextColor(0xFF9CB4D8.toInt())
        }
        root.addView(help)
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 11)
        }
    }

    private fun hasAudioPermission() =
        checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.firstOrNull() == PackageManager.PERMISSION_GRANTED) {
            findViewById<Button>(android.R.id.content)?.performClick()
        }
    }
}
