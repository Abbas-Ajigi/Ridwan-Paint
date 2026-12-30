# Aplikasi Gambar

Kanvas gambar sederhana (Kotlin + Jetpack Compose): 6 warna, atur ketebalan, penghapus, urungkan, bersihkan.

## Struktur
```
AplikasiGambar/
├── .github/workflows/build.yml
├── .gitignore
├── README.md
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew
├── gradlew.bat
├── gradle/wrapper/
│   ├── gradle-wrapper.jar
│   └── gradle-wrapper.properties
└── app/
    ├── build.gradle.kts
    └── src/main/
        ├── AndroidManifest.xml
        └── java/com/example/gambar/MainActivity.kt
```

## Build lewat GitHub Actions
Buat repository kosong di GitHub, lalu dari folder ini:
```
git init
git add .
git update-index --chmod=+x gradlew
git commit -m "Versi awal"
git branch -M main
git remote add origin https://github.com/USERNAME/REPO.git
git push -u origin main
```
Buka tab **Actions** > **Build APK**, tunggu selesai, lalu unduh artifact `aplikasi-gambar-debug` (berisi `app-debug.apk`).

## Build lokal
Butuh JDK 17 dan Android SDK 35 (`ANDROID_HOME` atau `local.properties`).
- Linux/macOS: `./gradlew assembleDebug`
- Windows: `gradlew.bat assembleDebug`
