# Memasang Firebase

Tanpa Firebase, WhatsKids tetap berfungsi penuh dan semua data hanya tersimpan di TV. Firebase dibutuhkan
untuk dua hal: menyamakan profil dan kemajuan anak antar TV, dan menambah video tanpa memperbarui aplikasi.

## Langkah

1. Buat proyek di https://console.firebase.google.com. Google Analytics tidak dibutuhkan; biarkan mati.
2. Tambahkan aplikasi Android dengan nama paket `com.whatskids.tv`.
3. Unduh `google-services.json`, lalu letakkan di folder `app/`. Berkas ini diabaikan Git.
4. **Authentication** > Sign-in method: aktifkan **Email/Password** saja.
5. **Firestore Database**: buat database `(default)` dalam mode *production*, di lokasi terdekat (misalnya Jakarta).
6. **Storage**: aktifkan. Firebase bisa meminta paket berbayar Blaze untuk langkah ini; periksa harganya dulu.
7. Pasang aturan keamanan dari folder ini, dengan ID proyek Anda sendiri:

   ```
   npm install -g firebase-tools
   firebase login
   firebase deploy --only firestore,storage --project ID-PROYEK-ANDA
   ```

   Aturan Storage membaca Firestore. Bila diminta izin untuk itu, setujui.

8. Build ulang aplikasi. Orang tua bisa masuk lewat Area orang tua > Akun.

Jangan memakai mode *test* untuk Firestore atau Storage: mode itu membuka semua data ke publik.

## Menambah video

1. Unggah video dan gambarnya ke Storage: `contents/{id}/video.mp4` dan `contents/{id}/gambar.jpg`.
   `{id}` hanya boleh berisi huruf, angka, `-`, dan `_`.
2. Buat dokumen Firestore `contents/{id}`:

| Kolom | Tipe | Contoh |
|---|---|---|
| `title` | string | `Kereta angka` |
| `contentType` | string | `video` |
| `ageMin`, `ageMax` | number | `2`, `5` |
| `language` | string | `id`, `en`, atau `all` |
| `thumbnail` | string | `contents/kereta/gambar.jpg` |
| `mediaUrl` | string | `contents/kereta/video.mp4` |
| `isOffline` | boolean | `true` hanya bila hak pakainya mengizinkan video disimpan di TV |
| `isPublished` | boolean | `true` agar tampil di TV |
| `sortOrder` | number | `1` |
| `updatedAt` | timestamp | ganti setiap kali berkasnya diganti, supaya TV mengunduh ulang |

`description`, `category`, `duration`, `createdAt`, dan koleksi `categories` boleh diisi, tetapi belum dipakai
aplikasi. Dokumen yang tidak lengkap atau menunjuk ke alamat di luar foldernya sendiri dilewati.

Mengisi lewat Firebase Console adalah cara paling sederhana. Bila kelak membuat halaman admin, akunnya perlu
custom claim `admin: true` yang dipasang lewat Admin SDK di server. Kunci admin tidak pernah boleh masuk ke aplikasi TV.

## Data yang disalin

Hanya setelah orang tua masuk akun: nama panggilan, avatar, kelompok usia, bahasa belajar, kemajuan pelajaran,
riwayat dan kesukaan video, serta kebiasaan harian. Gambar buatan anak, waktu main,
batas waktu, dan pilihan isi tetap di TV.

| Kejadian | Hasil |
|---|---|
| Satu kegiatan dimainkan di dua TV | Posisi mengikuti yang terbaru; bintang memakai angka terbesar, tidak pernah berkurang |
| Profil diubah di dua TV | Perubahan terbaru menang |
| Profil dihapus | Hilang dari akun dan semua TV yang memakai akun itu |
| Masuk dengan akun lain | Profil milik akun pertama tetap di TV, tetapi tidak disalin ke akun kedua |

Bintang yang didapat di dua TV saat keduanya tanpa internet tidak dijumlahkan.

## Menguji

```
firebase emulators:exec --project demo-whatskids "python3 tests/uji_rules.py"   # aturan keamanan
firebase emulators:start --project demo-whatskids                              # untuk uji sinkronisasi di emulator TV
```

Awalan `demo-` membuat emulator tidak pernah menghubungi proyek sungguhan. Butuh Java 25 dan Node.js 22 atau lebih baru.
