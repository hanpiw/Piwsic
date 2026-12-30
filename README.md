# Layang

Pemutar YouTube Music untuk Android dengan **lirik mengambang**: baris lirik yang sedang dinyanyikan tetap tampil di atas aplikasi atau game lain, dan semua sentuhan tetap masuk ke aplikasi atau game itu.

*An Android YouTube Music client with floating lyrics that stay on top of other apps and games and let every touch through. A fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist).*

> [!NOTE]
> "Layang" masih nama sementara, dan ikonnya masih ikon Metrolist.

## Lirik mengambang

- Muncul otomatis saat musik diputar dan kamu pindah ke aplikasi lain. Hilang lagi saat kamu kembali, menjeda musik, atau mengunci layar.
- Tidak menangkap sentuhan sama sekali, jadi tombol di bawah teks tetap bisa ditekan.
- Kata yang sudah dinyanyikan disorot kalau sumber liriknya punya waktu per kata.
- Posisi (bawah, tengah, atas), jarak dari tepi, ukuran teks, opasitas, latar, dan baris kedua (baris berikutnya atau terjemahan) bisa diatur.
- Ada tile Setelan Cepat untuk menyalakan atau mematikannya tanpa keluar dari game.

### Cara menyalakan

1. Buka **Pengaturan → Lirik → Lirik mengambang**, lalu nyalakan.
2. Izinkan **Tampilkan di atas aplikasi lain** di layar yang terbuka.
3. Di Android 15 ke atas, izin itu bisa terkunci untuk aplikasi yang dipasang dari file APK. Buka **Info aplikasi → ⋮ → Izinkan setelan terbatas**, lalu ulangi langkah 2.

### Batasan

- Lagu harus punya lirik tersinkron. Lirik tanpa waktu tidak ditampilkan.
- Mulai Android 12, sistem memblokir sentuhan di bawah overlay yang opasitasnya di atas batas sistem (bawaannya 80%). Karena itu opasitas di aplikasi ini dibatasi sampai angka itu.
- Aplikasi tertentu, misalnya aplikasi bank, boleh menyembunyikan semua overlay atau menolak sentuhan selama ada overlay. Itu keputusan aplikasi tersebut dan tidak bisa diakali dari sini.

## Build

Butuh JDK 25 dan Android SDK Platform 37.2. Detailnya ada di [docs/development.md](docs/development.md).

```bash
git submodule update --init --recursive
./gradlew :androidApp:assembleStandardDebug
```

APK-nya ada di `androidApp/build/outputs/apk/standard/debug/`.

Kode fitur ini ada di `androidApp/src/main/kotlin/com/metrolist/android/floatinglyrics/`. Nama paket Kotlin sengaja tetap `com.metrolist` supaya pembaruan dari Metrolist mudah digabung.

## Lisensi dan kredit

Layang adalah perangkat lunak bebas berlisensi [GNU GPL v3.0](LICENSE). Siapa pun yang membagikan APK-nya, termasuk versi yang sudah diubah, wajib menyediakan source code yang sesuai dengan lisensi yang sama.

Layang adalah versi modifikasi dari [Metrolist](https://github.com/MetrolistGroup/Metrolist), dicabangkan pada 30 Desember 2026 dari commit [`ea563b4`](https://github.com/MetrolistGroup/Metrolist/commit/ea563b4). Hak cipta kode asalnya milik para kontributor Metrolist. Perubahan utama: lirik mengambang, nama dan ID aplikasi, serta pembaruan otomatis yang dimatikan.

Layang tidak berafiliasi dengan Metrolist, YouTube, YouTube Music, atau Google. Pemutaran memakai API tidak resmi YouTube, bisa berhenti berfungsi sewaktu-waktu, dan bisa melanggar Ketentuan Layanan YouTube.
