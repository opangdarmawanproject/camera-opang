# CineLens — Kamera Pro Native + 20 Tema Film Dunia

Aplikasi kamera Android 100% gratis, offline, tanpa token, tanpa registrasi, dan tanpa API key. Dirancang untuk mempertahankan kualitas sensor kamera asli smartphone (termasuk Realme 13 Pro+) dengan output `MAXIMIZE_QUALITY`, JPEG 100%, EXIF utuh, serta 20 tema stiker film terkenal dunia (100+ stiker vektor & 20 bingkai sinema).

## Cara Download & Install APK dari GitHub Actions

1. Buka tab **Actions** di repositori GitHub ini.
2. Pilih workflow **Build CineLens APK** (atau klik **Run workflow** untuk memulai build manual).
3. Setelah selesai (centang hijau), gulir ke bagian **Artifacts** dan unduh **CineLens-APK**.
4. Ekstrak file ZIP lalu instal `app-debug.apk` langsung di smartphone Android / Realme 13 Pro+ Anda.

## Build Lokal (Android Studio / Terminal)

```bash
chmod +x gradlew
./gradlew :app:assembleDebug
```

File `debug.keystore` akan otomatis dibuat ulang dari `debug.keystore.base64` saat build pertama kali dijalankan.
