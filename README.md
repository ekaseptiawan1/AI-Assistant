# AI Assistant

Aplikasi Android native (Kotlin) untuk prototipe asisten suara berbahasa Indonesia.

## Build APK
GitHub Actions membangun APK debug setiap ada push ke branch `main`, atau dapat dijalankan manual melalui tab Actions.

## Cara uji
1. Buka workflow **Android APK** di tab Actions.
2. Tunggu sampai proses build berstatus berhasil.
3. Unduh artifact `AI-Assistant-debug`.
4. Pasang APK di perangkat Android.
5. Berikan izin mikrofon dan notifikasi.
6. Buka aplikasi lalu tekan **MULAI MENDENGARKAN**.
7. Ucapkan **“Hey AI Assistant”**, lalu perintah seperti **“buka YouTube”** atau **“putarkan video komedi di YouTube”**.

## Batasan prototipe 0.1.0
- Wake phrase saat layanan aktif masih memakai Android SpeechRecognizer, bukan mesin wake-word lokal khusus. Perilaku pengenalan kontinu berbeda antar perangkat dan layanan speech.
- Pencarian YouTube membuka halaman hasil pencarian; pemutaran otomatis di aplikasi YouTube tidak dijamin oleh Android/YouTube.
- Perintah aplikasi yang didukung pada versi awal: YouTube, WhatsApp, Chrome, kamera.
- Pemahaman percakapan AI, pemicu saat perangkat baru boot, dan pemrosesan wake-word offline khusus belum termasuk.

## Privasi
Mikrofon aktif hanya setelah pengguna menekan tombol mulai dan memberikan izin. Layanan foreground menampilkan notifikasi selama mendengarkan.
