# zcx

Aplikasi Android ringan untuk memantau dan melancarkan HP, tanpa root dan tanpa library tambahan.

## Fitur
- Monitor RAM, penyimpanan, baterai (suhu, voltase), info perangkat, real-time
- Boost RAM: kirim perintah bersihkan proses background aplikasi user
- Scan & hapus file sampah (.tmp .log .dmp .chk, folder .thumbnails, cache zcx) dengan konfirmasi
- Animasi 0.5x / 1x (butuh izin ADB sekali, lihat bawah)
- Pintasan: kelola aplikasi, optimasi baterai, penyimpanan, Opsi Developer

## Izin animasi (sekali saja, tanpa root)
```
adb shell pm grant com.zenn.zcx android.permission.WRITE_SECURE_SETTINGS
```

## Build APK
Push ke branch `main`. GitHub Actions membuat APK debug dan menaruhnya otomatis di tab **Releases** (`zcx-debug.apk`).
Atau lokal: `gradle assembleDebug` (Gradle 8.7, JDK 17, Android SDK 34).
