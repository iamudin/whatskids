# Menerbitkan WhatsKids

Yang sudah disiapkan proyek ini: build rilis yang dikecilkan R8, paket `.aab`, dan uji otomatis pada build rilis di
emulator Android TV tanpa internet. Yang hanya bisa dilakukan pemilik aplikasi: kunci rilis, akun Play Console, dan
kebijakan privasi yang bisa dibuka publik.

## 1. Kunci rilis

Buat sekali saja, di komputer Anda sendiri. `keytool` ikut terpasang bersama Android Studio.

```
keytool -genkeypair -v -keystore whatskids-rilis.jks -alias whatskids -keyalg RSA -keysize 4096 -validity 10000
```

Buat `keystore.properties` di folder utama proyek:

```
storeFile=whatskids-rilis.jks
storePassword=...
keyAlias=whatskids
keyPassword=...
```

Kedua berkas diabaikan Git. Simpan salinannya di tempat aman dan jangan mengirimkannya lewat chat atau email:
kunci yang hilang membuat aplikasi sulit diperbarui, kunci yang bocor membuat orang lain bisa meniru aplikasi ini.

## 2. Build

1. Pasang `app/google-services.json` bila memakai Firebase (lihat [`firebase/README.md`](../firebase/README.md)).
2. Naikkan `versionCode` di `app/build.gradle.kts` untuk setiap unggahan.
3. `./gradlew :app:bundleRelease` menghasilkan `app/build/outputs/bundle/release/app-release.aab`.
4. Coba di TV sungguhan: `./gradlew :app:assembleRelease`, lalu pasang APK-nya. APK debug lama harus dihapus dulu.

## 3. Play Console

| Bagian | Isi untuk aplikasi ini |
|---|---|
| Faktor bentuk | Tambahkan Android TV, lalu unggah banner dan minimal satu tangkapan layar TV |
| Target audiens | 5 tahun ke bawah. Aplikasi wajib mengikuti kebijakan Families |
| Iklan | Tidak ada |
| Akses aplikasi | Jelaskan bahwa Area orang tua dibuka dengan menjawab soal perkalian, lalu membuat PIN |
| Rating konten | Isi kuesionernya; aplikasi tanpa rating tidak diizinkan |
| Kebijakan privasi | Wajib berupa halaman web. Drafnya di [`kebijakan-privasi.md`](kebijakan-privasi.md) |
| Penghapusan akun | Bila Firebase dipasang: sudah ada di aplikasi (Akun > Hapus akun), tetapi Google juga meminta halaman web |

Jawaban untuk formulir **Data safety**:

| Data | Tanpa Firebase | Dengan Firebase, setelah orang tua masuk |
|---|---|---|
| Email orang tua | Tidak dikumpulkan | Dikumpulkan, untuk pengelolaan akun, opsional |
| Nama panggilan anak | Tidak dikumpulkan | Dikumpulkan, untuk fungsi aplikasi, opsional |
| Aktivitas di aplikasi (kemajuan, riwayat video) | Tidak dikumpulkan | Dikumpulkan, untuk fungsi aplikasi, opsional |
| Dibagikan ke pihak lain | Tidak | Tidak. Google bertindak sebagai penyedia layanan |
| Dienkripsi saat dikirim | – | Ya |
| Bisa dihapus pengguna | – | Ya |

"Dikumpulkan" berarti dikirim keluar dari perangkat. Periksa lagi jawabannya bila fitur atau pustaka berubah.

## 4. Hasil pemeriksaan

| Pemeriksaan | Cara |
|---|---|
| Buka dari nol 0,9–1,6 detik, memori sekitar 49 MB saat memutar video, APK 14 MB, AAB 19 MB | Diukur di emulator pada build rilis; TV murah bisa lebih lambat |
| Tidak ada iklan, analitik, chat, `WebView`, lokasi, mikrofon, kamera, atau ID iklan | Daftar izin APK rilis diuji di CI |
| Halaman masuk lewat browser bawaan Firebase dibuang | Manifest APK rilis diuji di CI |
| Data anak tidak ikut cadangan cloud atau pindah perangkat | `allowBackup=false` dan `data_extraction_rules.xml` |
| Hanya koneksi HTTPS | Bawaan Android; pengecualian untuk emulator hanya ada di build debug |
| PIN di-hash, disegel Keystore, dan dibatasi percobaannya | `SecureParentLockTest` |
| Data keluarga hanya bisa dibaca akunnya sendiri | `firebase/tests/uji_rules.py` |
| Log rilis tidak memuat isi pesan kesalahan | `AndroidLogger` |
| Screensaver ditahan hanya saat video atau gerakan berjalan | Diuji di CI |
| Mendukung 64-bit dan halaman memori 16 KB | `zipalign` pada APK rilis di CI |
| Target API | 36, di atas batas minimal Android TV |

## 5. Sebelum terbit

- [ ] Dicoba di minimal satu TV sungguhan, termasuk TV murah dengan RAM kecil. Emulator tidak mewakili kecepatannya.
- [ ] Suara narator didengarkan untuk kedua bahasa; kualitasnya bergantung pada mesin suara TV.
- [ ] Bila memakai Firebase: daftar, masuk, dua TV, dan hapus akun dicoba dengan proyek sungguhan.
- [ ] Kebijakan privasi dilengkapi, diperiksa, dan sudah bisa dibuka publik.
- [ ] Beberapa anak usia 2–5 tahun mencoba bersama orang tuanya.
