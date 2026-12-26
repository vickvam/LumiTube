# LumiTube · 26 Desember 2026

**Versi 0.1.0** · [Repositori publik](https://github.com/vickvam/LumiTube) · [Prarilis](https://github.com/vickvam/LumiTube/releases/tag/v0.1.0) · [APK universal](https://github.com/vickvam/LumiTube/releases/download/v0.1.0/LumiTube-v0.1.0-universal.apk)

Pemutar video Android 8+ untuk tamu, aplikasi **id.lumitube**, versionCode 1. UI Liquid Blue menggunakan logo kiriman. Tujuan jangka panjang adalah pemutar stabil untuk HP terbatas, pencarian dan pengelolaan video tanpa biaya layanan wajib.

## Titik lanjut

- Sumber APK ada di commit 0d9ed1f. [Build #6](https://github.com/vickvam/LumiTube/actions/runs/51961612542) dan [publikasi](https://github.com/vickvam/LumiTube/actions/runs/51965091446) berhasil. Empat paket diverifikasi ulang. File universal yang diunduh lewat URL publik identik dengan yang ditandatangani.
- Arsitektur Kotlin MVVM satu modul, Compose, DataStore, OkHttp, Coil, Media3, koleksi JSON lokal dan filter batch Rust/JNI. [Arsitektur](ARCHITECTURE.md) dan [desain](DESIGN_SYSTEM.md).
- Katalog NASA dinamis, klip terkurasi, URL media HTTPS. Belum ada YouTube, OAuth, komentar atau notifikasi. Riset pemutar [Flow](https://github.com/Flow-Tube/Flow) dan [Sonavelt](https://github.com/Agapenordev/sonavelt) sebatas referensi proyek. Jangan gunakan metode ekstraksi.
- Fungsi inti ada di [checklist](FEATURES.md). 25/30 sasaran awal tersedia dalam kode. Itu bukan progres seluruh produk. Gestur dan batasnya ada di [panduan](GESTURES.md). Mode Ringan adalah satu switch manual OFF secara default.
- [QA](TEST_RESULTS.md) mencakup tes host, emulator dan jaringan nyata. [Performa](PERFORMANCE.md) mencatat sampel RAM dan mikrobenchmark. Belum ada angka perbandingan RAM dua mode, pengujian fisik atau pembaruan lintas versi.
- Baca [kendala](KNOWN_ISSUES.md), [roadmap](ROADMAP.md) dan [spesifikasi kerja](MASTER_SPEC.md). Spesifikasi menata ulang 40 bagian dalam bentuk ringkasan. Periksa kode dan hasil CI sebelum memulai tahap baru.
- Prioritas berikutnya adalah uji update dengan versi kedua dan sertifikat yang sama, migrasi Room, filter dan histori pencarian, lalu evaluasi pemutar YouTube resmi. Jangan mengganti kunci penandatanganan saat berganti sesi. Apabila akses penandatanganan tidak ada, selesaikan pengujian debug dan pulihkan akses sebelum rilis.

## Bukti dan tindak lanjut

SHA-256 APK universal yang diunduh ulang dari GitHub adalah `ebff90c4d2cd22a7a0dff25fcd44fdba3aa908c953a5aa9b018d666a2a0f306b`. Cocok dengan manifest, digest API GitHub dan paket lokal. Informasi penandatanganan publik terdapat di AGENTS.md. Kunci privat berada di luar repositori. Belum ada cadangan resmi di GitHub Secrets.

Pengujian lint lokal mencatat 0 error dan 16 peringatan. Pada emulator Android 15 RAM 2 GB, PSS APK rilis sesaat setelah membuka Beranda adalah 49,8 MiB. Pengujian beban jangka panjang belum dilakukan.

[Uji APK publik Android 14](https://github.com/vickvam/LumiTube/actions/runs/51965702992) berhasil. Switch awal OFF dan perubahan tetap tersimpan setelah force-stop. GitHub merespons pemeriksaan versi terkini. Lihat [bukti layar](TEST_RESULTS.md). Hasil matriks adalah 21/170 penuh (12,4%), 3 sebagian, 141 belum diuji dan 5 tidak didukung.
