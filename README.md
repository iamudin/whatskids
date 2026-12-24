# WhatsKids

SuperApp edukasi dan hiburan anak usia 2–5 tahun untuk Android TV / Google TV.
Package: `com.whatskids.tv`. Status: **Phase 2 (Home & Navigation)**.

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

- Splash, Welcome, pemilihan profil, dan formulir profil anak empat langkah dengan keyboard huruf sendiri.
- Sampai 5 profil anak, tersimpan hanya di TV (Room). Tanpa login.
- Home: header, hero, menu utama, rekomendasi sesuai usia, dan kebiasaan baik.
- Fokus kembali ke kartu yang sama setelah tombol Back.
- Antarmuka selalu berbahasa Indonesia. Teks Inggris di `values-en` disiapkan untuk pilihan bahasa di Phase 8.

## Yang masih sementara

- `feature/comingsoon`: satu layar bersama untuk semua kartu yang belum dibangun, ditandai jelas di UI.
- Tombol orang tua membuka layar sementara yang sama. Parent Mode dan PIN dibangun di Phase 8.
- Baris Continue Learning belum tampil karena belum ada aktivitas nyata untuk dilanjutkan (Phase 3).
- Mengubah dan menghapus profil belum tersedia; keduanya masuk Parent Mode.

## Struktur

```
core/common         Logger
core/designsystem   tema dan komponen bersama
core/database       database Room
core/navigation     rute dan NavHost
domain              model dan interface repository, tanpa kode Android
data                entity, DAO, dan implementasi repository
di                  AppContainer
feature/*           satu folder per layar: UiState, ViewModel, Screen
```

Paket yang belum punya isi sengaja tidak dibuat: `core/media` (Phase 3), `core/network` (Phase 7),
dan `feature/parental` (Phase 8).

## Keputusan arsitektur

| Keputusan | Alasan | Konsekuensi |
|---|---|---|
| Satu modul Gradle | Kode masih kecil dan sesuai struktur yang diminta | Batas antar paket dijaga lewat disiplin, bukan compiler |
| DI manual lewat `AppContainer` | Belum perlu plugin dan code generation | Tinjau pindah ke Hilt di Phase 7 saat Firebase masuk |
| Kotlin bawaan AGP 9 | Plugin `kotlin.android` tidak lagi dipakai | Versi Kotlin mengikuti plugin Compose |
| `LazyRow` dari Compose Foundation | Versi `tv-foundation` sudah deprecated | `tv-foundation` tidak dibutuhkan |
| Room dipakai sejak Phase 2 | Profil anak harus tersimpan, dan Room memang database akhirnya | Tidak perlu memindahkan data di Phase 7. Setiap perubahan tabel butuh migrasi, skemanya ada di `app/schemas` |
| Id profil dibawa oleh rute Home | Tidak ada status "profil aktif" global yang bisa tidak sinkron | Layar yang butuh profil menerima id lewat rute |
| Firebase dan Media3 belum ditambahkan | Belum ada kode yang memakainya | Ditambahkan pada fasenya |
| minSdk 26 | Adaptive icon dan perilaku Keystore yang lebih seragam | TV Android 7 ke bawah tidak didukung |

AGP dikunci di 9.4.1, bukan 9.5, karena Kotlin 2.5.0 baru mendukung AGP sampai 9.4.1.

## Lisensi aset

Ilustrasi Bimo dan ikon dibuat khusus untuk proyek ini. Font Poppins © The Poppins Project Authors,
SIL Open Font License 1.1 (https://scripts.sil.org/OFL); lisensinya tercantum di metadata font.
