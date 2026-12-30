# Piwsic

![Piwsic](assets/piwsic/banner.png)

Pemutar YouTube Music untuk Android dengan **lirik mengambang** dan desain **Memphis**: baris lirik yang sedang dinyanyikan tetap tampil di atas aplikasi atau game lain, dan semua sentuhan tetap masuk ke aplikasi atau game itu.

*An Android YouTube Music client with a Memphis look and floating lyrics that stay on top of other apps and games and let every touch through. A fork of [Metrolist](https://github.com/MetrolistGroup/Metrolist).*

Semua fitur dan pengaturan Metrolist tetap ada. Login memakai akun YouTube Music langsung dari aplikasi, tanpa server tambahan.

## Unduh

[![Versi terbaru](https://img.shields.io/github/v/release/hanpiw/Piwsic?label=versi&color=ff6fae)](https://github.com/hanpiw/Piwsic/releases/latest)

APK terbaru dan catatan versinya ada di [halaman Releases](https://github.com/hanpiw/Piwsic/releases/latest). Unduh file `.apk`, buka, lalu izinkan pemasangan dari browser atau pengelola file kamu. Butuh Android 7.0 ke atas.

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

## Desain Memphis

- Latar krem dengan segitiga, lingkaran, zigzag, dan kisi titik.
- Pink, cyan, kuning, dan ungu, dengan garis hitam 2,5 dan bayangan tegas di tiap elemen, serta sudut tajam.
- Judul memakai font Lilita One.

Warna wallpaper, warna sampul lagu, dan warna pilihan sendiri tetap bisa dipakai: buka **Pengaturan → Tampilan**, lalu matikan **Warna Piwsic**. Font bisa diganti di **Pengaturan → Tampilan → Font**.

Komponennya ada di `shared/src/commonMain/kotlin/com/metrolist/shared/ui/memphis/`. Nama dan parameternya sama dengan komponen Material 3, jadi layar cukup mengganti baris `import`.

## Build

Butuh JDK 25 dan Android SDK Platform 37.2. Detailnya ada di [docs/development.md](docs/development.md).

```bash
git submodule update --init --recursive
./gradlew :androidApp:assembleStandardDebug
```

APK-nya ada di `androidApp/build/outputs/apk/standard/debug/`.

Kode lirik mengambang ada di `androidApp/src/main/kotlin/com/metrolist/android/floatinglyrics/`. Nama paket Kotlin sengaja tetap `com.metrolist` supaya pembaruan dari Metrolist mudah digabung.

## Lisensi dan kredit

Piwsic adalah perangkat lunak bebas berlisensi [GNU GPL v3.0](LICENSE). Siapa pun yang membagikan APK-nya, termasuk versi yang sudah diubah, wajib menyediakan source code yang sesuai dengan lisensi yang sama.

Piwsic adalah versi modifikasi dari [Metrolist](https://github.com/MetrolistGroup/Metrolist), dicabangkan pada 30 Desember 2026 dan terakhir disamakan dengan commit [`e009c9a`](https://github.com/MetrolistGroup/Metrolist/commit/e009c9a). Hak cipta kode asalnya milik para kontributor Metrolist. Perubahan utama: lirik mengambang, desain Memphis, nama, logo, dan ID aplikasi, serta pembaruan otomatis yang dimatikan. Font Lilita One berlisensi [SIL OFL 1.1](shared/src/commonMain/composeResources/files/licenses/lilita-one/OFL.txt).

Piwsic tidak berafiliasi dengan Metrolist, YouTube, YouTube Music, atau Google. Pemutaran memakai API tidak resmi YouTube, bisa berhenti berfungsi sewaktu-waktu, dan bisa melanggar Ketentuan Layanan YouTube.
