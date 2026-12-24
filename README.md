# WhatsKids

SuperApp edukasi dan hiburan anak usia 2–5 tahun untuk Android TV / Google TV.
Package: `com.whatskids.tv`. Status: **Phase 1 (Foundation)**.

## Menjalankan

Kebutuhan: Android Studio Quail 4 (2026.1.4) atau lebih baru, dan SDK Platform 37.1.

1. Buka folder `WhatsKids` di Android Studio, lalu tunggu Gradle Sync selesai.
2. Device Manager > Create Device > TV > **Television (1080p)**, image Android TV API 34.
3. Pilih `app`, tekan Run. Gunakan tombol panah, Enter, dan Esc sebagai remote.

Lewat terminal:

```
./gradlew :app:assembleDebug              # APK: app/build/outputs/apk/debug/
./gradlew :app:testDebugUnitTest          # unit test
./gradlew :app:connectedDebugAndroidTest  # uji remote, emulator TV harus menyala
```

Lewat GitHub: `.github/workflows/android.yml` membangun APK, membuka aplikasi di emulator
Android TV, menguji D-pad, dan menyimpan screenshot. Hasilnya ada di tab Actions > Artifacts.

## Yang sudah ada

- Home dengan enam kartu menu yang dapat dijelajahi dengan remote.
- Satu layar sementara untuk bagian yang belum dibangun (`feature/section`), ditandai jelas di UI.
- Design system: warna, tipografi, bentuk, jarak, dan komponen fokus yang seragam.
- Bahasa Indonesia (default) dan Inggris, mengikuti bahasa perangkat.

## Struktur

```
core/common         Logger
core/designsystem   tema dan komponen bersama
core/navigation     rute dan NavHost
domain              model dan interface repository, tanpa kode Android
data                implementasi repository
di                  AppContainer
feature/*           satu folder per layar: UiState, ViewModel, Screen
```

Paket yang belum punya isi sengaja tidak dibuat: `core/media` (Phase 3), `core/database` dan
`core/network` (Phase 7), `feature/profile` (Phase 2), `feature/parental` (Phase 8).

## Keputusan arsitektur

| Keputusan | Alasan | Konsekuensi |
|---|---|---|
| Satu modul Gradle | Kode masih kecil dan sesuai struktur yang diminta | Batas antar paket dijaga lewat disiplin, bukan compiler |
| DI manual lewat `AppContainer` | Belum perlu plugin dan code generation | Tinjau pindah ke Hilt di Phase 7 saat Room dan Firebase masuk |
| Kotlin bawaan AGP 9 | Plugin `kotlin.android` tidak lagi dipakai | Versi Kotlin mengikuti plugin Compose |
| `LazyRow` dari Compose Foundation | Versi `tv-foundation` sudah deprecated | `tv-foundation` tidak dibutuhkan |
| Firebase, Room, Media3 belum ditambahkan | Belum ada kode yang memakainya | Ditambahkan pada fasenya |
| minSdk 26 | Adaptive icon dan perilaku Keystore yang lebih seragam | TV Android 7 ke bawah tidak didukung |

AGP dikunci di 9.4.1, bukan 9.5, karena Kotlin 2.5.0 baru mendukung AGP sampai 9.4.1.

## Lisensi aset

Ilustrasi Bimo dan ikon dibuat khusus untuk proyek ini. Font Poppins © The Poppins Project Authors,
SIL Open Font License 1.1 (https://scripts.sil.org/OFL); lisensinya tercantum di metadata font.
