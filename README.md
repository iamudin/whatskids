# WhatsKids

SuperApp edukasi dan hiburan anak usia 2–5 tahun untuk Android TV / Google TV.
Package: `com.whatskids.tv`. Status: **Phase 7 (Firebase & Offline)**.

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
- Belajar: 11 topik (huruf, angka, menghitung, warna, bentuk, hewan, suara hewan, benda, anggota tubuh,
  kendaraan, bahasa dasar), masing-masing diakhiri kuis pendek tanpa hukuman.
- Bermain: 9 mini game (tebak gambar, tebak suara, pilih gambar, hitung benda, cocokkan warna dan bentuk,
  puzzle, kelompokkan, lanjutkan pola). Tanpa batas waktu, nyawa, atau hukuman; setiap permainan selesai memberi satu bintang.
- Dongeng: 6 cerita asli dua bahasa dengan ilustrasi dan narasi, dilanjutkan dari halaman terakhir.
- Kreasi: 6 gambar mewarnai, menggambar bebas di kotak 16×10, pola, dan galeri. Karya tersimpan otomatis.
- Video: 6 animasi asli dengan musik dan teks dua bahasa. Bisa dijeda, digeser 10 detik, disukai, dan
  dilanjutkan dari posisi terakhir. Semua video ada di dalam aplikasi, jadi bisa ditonton tanpa internet.
- Aktivitas: 5 rangkaian gerak bersama Bimo yang maju sendiri, dan panduan kebiasaan baik. Anak sendiri yang
  menandai kebiasaan hari ini; TV tidak memeriksa apa pun.
- Sinkronisasi antar TV dan katalog video dari cloud, aktif bila Firebase dipasang. Caranya ada di
  [`firebase/README.md`](firebase/README.md). Tanpa Firebase, semua data tetap di TV.
- Materi tersedia dalam bahasa Indonesia dan Inggris, mengikuti bahasa belajar di profil.
- Progress per anak, baris Lanjutkan belajar, dan pelajaran yang dilanjutkan dari kartu terakhir.
- Fokus kembali ke kartu yang sama setelah tombol Back.
- Antarmuka selalu berbahasa Indonesia. Teks Inggris di `values-en` disiapkan untuk pilihan bahasa di Phase 8.

## Yang masih sementara

- Tombol orang tua membuka layar sementara. Parent Mode dan PIN dibangun di Phase 8.
- Layar masuk akun orang tua dan pilihan mengunduh video cloud ada di Phase 8, jadi sinkronisasi belum bisa dipakai dari layar.
- Aplikasi belum mengenali gerakan anak; rangkaian gerak hanya memberi contoh dan aba-aba.
- Suara hewan masih berupa tiruan bunyi yang diucapkan narator, bukan rekaman hewan asli.
- Mengubah dan menghapus profil belum tersedia; keduanya masuk Parent Mode.

## Menambahkan rekaman suara

Semua kalimat dibacakan suara bawaan TV. Rekaman bisa menggantikannya satu per satu tanpa mengubah kode:
letakkan file `.mp3`, `.m4a`, atau `.wav` di folder berikut, lalu build ulang.

```
app/src/main/assets/audio/id/   rekaman bahasa Indonesia
app/src/main/assets/audio/en/   rekaman bahasa Inggris
```

| Dipakai untuk | Pola nama | Contoh |
|---|---|---|
| Membacakan kartu | `{topik}_{item}` | `letters_a.mp3`, `sounds_cat.mp3`, `colors_red.mp3` |
| Pertanyaan kuis | `{topik}_{item}_tanya` | `colors_red_tanya.mp3` |
| Halaman cerita | `{cerita}_{halaman}` | `story_rabbit_1.mp3` |

Nama topik ada di `CatalogItem.kt`, nama item di `data/local/content/`. Pakai hanya rekaman yang Anda buat
sendiri atau yang lisensinya mengizinkan. Efek suara di `audio/fx` dibuat khusus untuk proyek ini.

## Struktur

```
core/common         Logger
core/designsystem   tema dan komponen bersama
core/database       database Room
core/media          pemutar klip, efek suara, dan narator
core/navigation     rute dan NavHost
core/network        status internet
domain              model dan interface repository, tanpa kode Android
data                entity, DAO, materi belajar, dan implementasi repository
data/remote         Firebase Auth, Firestore, dan Storage
data/sync           penyamaan data TV dan cloud
di                  AppContainer
feature/*           satu folder per layar: UiState, ViewModel, Screen
```

Paket yang belum punya isi sengaja tidak dibuat: `feature/parental` (Phase 8).

## Keputusan arsitektur

| Keputusan | Alasan | Konsekuensi |
|---|---|---|
| Satu modul Gradle | Kode masih kecil dan sesuai struktur yang diminta | Batas antar paket dijaga lewat disiplin, bukan compiler |
| DI manual lewat `AppContainer` | Masih terbaca dalam satu berkas, juga setelah Firebase masuk | Pindah ke Hilt bila modulnya bertambah |
| Kotlin bawaan AGP 9 | Plugin `kotlin.android` tidak lagi dipakai | Versi Kotlin mengikuti plugin Compose |
| `LazyRow` dari Compose Foundation | Versi `tv-foundation` sudah deprecated | `tv-foundation` tidak dibutuhkan |
| Room dipakai sejak Phase 2 | Profil anak harus tersimpan, dan Room memang database akhirnya | Tidak perlu memindahkan data saat sinkronisasi hadir. Setiap perubahan tabel butuh migrasi, skemanya ada di `app/schemas` |
| Id profil dibawa oleh rute Home | Tidak ada status "profil aktif" global yang bisa tidak sinkron | Layar yang butuh profil menerima id lewat rute |
| Materi belajar ditulis sebagai data Kotlin | Bisa dipakai tanpa internet dan salah ketik ketahuan saat build | Menambah pelajaran butuh build ulang; hanya video yang bisa ditambah lewat cloud |
| Narator memakai suara TV, rekaman opsional | Aplikasi langsung bersuara tanpa menunggu ratusan rekaman | Kualitas suara bergantung pada TV; bila tidak ada, layar menampilkan keterangan |
| Room menjadi sumber utama, cache Firestore dimatikan | Satu tempat penyimpanan offline, tidak ada dua versi data | Sinkronisasi ditulis sendiri di `data/sync`, dengan aturan konflik yang diuji |
| Plugin Google Services hanya dipasang bila `app/google-services.json` ada | Proyek bisa dibangun siapa saja tanpa konfigurasi rahasia | Tanpa berkas itu, fitur cloud mati dengan sendirinya |
| minSdk 26 | Adaptive icon dan perilaku Keystore yang lebih seragam | TV Android 7 ke bawah tidak didukung |

AGP dikunci di 9.4.1, bukan 9.5, karena Kotlin 2.5.0 baru mendukung AGP sampai 9.4.1.

## Lisensi aset

Ilustrasi Bimo, ikon, video, dan musik dibuat khusus untuk proyek ini. Font Poppins © The Poppins Project Authors,
SIL Open Font License 1.1 (https://scripts.sil.org/OFL); lisensinya tercantum di metadata font.
