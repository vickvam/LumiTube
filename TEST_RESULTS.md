# Hasil uji · 26 Desember 2026

## v0.1.0 · 0d9ed1f

| Pemeriksaan | Hasil |
|---|---|
| Kotlin/JVM | 7 lulus, 0 gagal |
| Rust host | 3 lulus, Clippy lulus |
| Lint debug lokal | 0 error, 16 peringatan |
| [Android 14](https://github.com/vickvam/LumiTube/actions/runs/51961612542/job/160656897202) | 4/4, 14,279 detik |
| [Android 15](https://github.com/vickvam/LumiTube/actions/runs/51961612542/job/160656897174) | 4/4, 13,971 detik |
| [Instalasi APK universal](https://github.com/vickvam/LumiTube/actions/runs/51965091446) | API 35, proses hidup dan Beranda tampil |
| APK, SHA-256, zipalign | 4/4, verifikasi tanda tangan v2 dan v3 |
| HP fisik | Belum diuji |

Empat tes instrumentasi diulang pada dua versi Android. PlaybackTest memeriksa play, pause dan resume memakai stream NASA. AppTest memeriksa hasil API NASA, posisi dan identitas player melalui mini dan pergantian profil, persistensi setelah rekreasi Activity serta JNI menggunakan 3.000 judul sintetis. Sebagian tindakan memanggil model secara langsung. Ini belum memvalidasi seluruh jalur sentuhan atau kualitas render video.

[Build dan artefak](https://github.com/vickvam/LumiTube/actions/runs/51961612542) · [Data performa](PERFORMANCE.md) · [Matriks 170 kasus](TEST_CASES.csv).

Kegagalan terdahulu dipertahankan di riwayat Actions. Run 2 tidak menemukan sdkmanager, run 3 tidak menemukan versi ui-test, run 4 kehilangan MainActivity pada tahap fondasi, run 5 gagal lint. Run 6 memperbaiki konfigurasi dan opt-in Media3 serta memakai LocalActivity. Verifikasi awal kemasan juga menemukan perbedaan tata letak ZIP yang diperbaiki dengan menjaga alignment ketika menandatangani.

Emulator lokal tanpa KVM tidak menyelesaikan boot dalam waktu uji. Hasil Android di atas berasal dari GitHub Actions, bukan emulator lokal.

## Pengujian APK publik · Android 14

[Installed update check #2](https://github.com/vickvam/LumiTube/actions/runs/51965702992) mengunduh APK universal langsung dari Releases, memeriksa SHA-256, memasang di emulator bersih, memeriksa switch awal OFF, mengaktifkannya dan mematikan paksa proses. Switch tetap ON setelah startup ulang. Cek update menampilkan **Tidak ada APK lebih baru** untuk 0.1.0. Uji pertama gagal mencari android.widget.Switch karena Compose memaparkan android.view.View yang checkable. Perbaikan hanya menyentuh cara tes mencari sakelar.

| Pengaturan | Cek update |
|---|---|
| ![Pengaturan](docs/settings.png) | ![Cek update](docs/update.png) |

**21/170 (12,4%)** skenario lulus penuh dalam cakupan yang dinyatakan, 3 sebagian, 141 belum diuji, 5 tidak didukung provider. Tes unit dan instrumentasi dapat mendukung beberapa skenario. Pengujian kondisi ada versi baru, pengunduhan otomatis dan instalasi sambil mempertahankan data tetap terbuka.
