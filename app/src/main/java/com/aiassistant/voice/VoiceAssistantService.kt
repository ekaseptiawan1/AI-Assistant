package com.aiassistant.voice

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import java.util.Locale

class VoiceAssistantService : Service(), RecognitionListener, TextToSpeech.OnInitListener {
    private var recognizer: SpeechRecognizer? = null
    private var tts: TextToSpeech? = null
    private var ready = false
    private var speaking = false

    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this, this)
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> { stopListening(); stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
            ACTION_START -> {
                startForeground(NOTIFICATION_ID, notification())
                startListening()
            }
        }
        return START_NOT_STICKY
    }

    private fun startListening() {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) {
            speak("Pengenalan suara tidak tersedia di perangkat ini.")
            return
        }
        if (recognizer == null) recognizer = SpeechRecognizer.createSpeechRecognizer(this).also { it.setRecognitionListener(this) }
        try {
            recognizer?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            })
        } catch (_: Exception) { restartListening() }
    }

    private fun restartListening() {
        if (!speaking) android.os.Handler(mainLooper).postDelayed({ startListening() }, 900)
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        if (isWakeWord(text)) handleWakeText(text)
    }

    override fun onResults(results: Bundle?) {
        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
        if (isWakeWord(text)) handleWakeText(text)
        else if (armed && text.isNotBlank()) handleCommand(text)
        else restartListening()
    }

    private var armed = false
    private fun isWakeWord(text: String) = text.lowercase(Locale("id", "ID")).let {
        it.contains("hey ai assistant") || it.contains("hai ai assistant") || it.contains("hei ai assistant")
    }

    private fun handleWakeText(text: String) {
        armed = true
        val command = text.substringAfter("assistant", "").trim()
        if (command.isNotBlank()) handleCommand(command) else speak("Ya, ada yang bisa saya bantu?")
    }

    private fun handleCommand(raw: String) {
        armed = false
        val command = raw.lowercase(Locale("id", "ID")).trim()
        when {
            command.contains("youtube") && (command.contains("putar") || command.contains("cari") || command.contains("film") || command.contains("video")) -> {
                val query = command
                    .replace("hey ai assistant", "").replace("di youtube", "")
                    .replace("youtube", "").replace("tolong", "").replace("putarkan", "")
                    .replace("putar", "").replace("carikan", "").replace("cari", "").trim()
                val search = if (query.isBlank()) "video populer" else query
                speak("Saya mencari $search di YouTube.")
                val url = "https://www.youtube.com/results?search_query=" + java.net.URLEncoder.encode(search, "UTF-8")
                val launch = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(launch)
            }
            command.contains("youtube") || command.contains("buka youtube") -> openApp("com.google.android.youtube", "YouTube")
            command.startsWith("buka ") -> {
                val appName = command.removePrefix("buka ").trim()
                val packageName = when (appName) {
                    "whatsapp" -> "com.whatsapp"
                    "chrome", "google chrome" -> "com.android.chrome"
                    "kamera", "camera" -> "com.android.camera"
                    "youtube" -> "com.google.android.youtube"
                    else -> null
                }
                if (packageName != null) openApp(packageName, appName) else speak("Saya belum mengenali aplikasi $appName.")
            }
            else -> speak("Saya mendengar $raw. Fitur memahami pertanyaan dengan AI akan ditambahkan pada tahap berikutnya.")
        }
    }

    private fun openApp(packageName: String, label: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            speak("Membuka $label.")
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        } else speak("Aplikasi $label tidak ditemukan.")
    }

    private fun speak(message: String) {
        speaking = true
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "assistant_reply")
        android.os.Handler(mainLooper).postDelayed({ speaking = false; restartListening() }, 2200)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("id", "ID")
            ready = true
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel(CHANNEL_ID, "AI Assistant aktif", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun notification(): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        return if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("AI Assistant sedang aktif")
            .setContentText("Ucapkan: Hey AI Assistant")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(open).setOngoing(true).build()
        else Notification.Builder(this).setContentTitle("AI Assistant aktif").setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
    }

    private fun stopListening() {
        recognizer?.destroy(); recognizer = null
        tts?.stop()
    }

    override fun onDestroy() { stopListening(); tts?.shutdown(); super.onDestroy() }
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onReadyForSpeech(params: Bundle?) {}
    override fun onBeginningOfSpeech() {}
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEndOfSpeech() { restartListening() }
    override fun onError(error: Int) { restartListening() }
    override fun onEvent(eventType: Int, params: Bundle?) {}

    companion object {
        const val ACTION_START = "com.aiassistant.voice.START"
        const val ACTION_STOP = "com.aiassistant.voice.STOP"
        private const val CHANNEL_ID = "ai_assistant_voice"
        private const val NOTIFICATION_ID = 42
    }
}
