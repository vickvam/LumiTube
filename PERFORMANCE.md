# Pengukuran 0.1.0

Data dari [Android run 6](https://github.com/vickvam/LumiTube/actions/runs/51961612542) pada emulator x86_64, 2 GB RAM. Sampel debug diambil sekitar enam detik setelah membuka Beranda. Angka PSS membagi penggunaan memori bersama antarproses.

| Sampel | Android 14 | Android 15 |
|---|---:|---:|
| PSS Beranda | 84,1 MiB | 92,3 MiB |
| Native Heap PSS | 23,3 MiB | 24,0 MiB |
| Rust JNI, total 20 filter | 5,17 ms | 3,49 ms |
| Kotlin, total 20 filter | 131,00 ms | 39,40 ms |

JNI diuji dengan 3.000 judul sintetis, tiga iterasi pemanasan serta 20 iterasi ukur, input gabungan telah disiapkan. Kotlin memakai dua pemeriksaan contains tanpa membedakan huruf besar. Hasil indeks sama pada dataset ini. Urutan tetap, waktu kompilasi JIT, biaya penyusunan batch dan perbedaan implementasi dapat memengaruhi angka. Jangan mengekstrapolasi ke seluruh aplikasi.

Mode Ringan mengubah batas cache thumbnail 24 → 8 MiB, lebar decode 800 → 400 piksel dan fade 180 → 0 ms. Batas ini bukan ukuran RAM yang pasti dihemat. Belum ada uji A/B RAM, CPU, GPU, frame time, baterai atau playback di HP fisik. Tidak ada perubahan kualitas video oleh toggle.

| APK | Byte |
|---|---:|
| Universal | 3.677.924 |
| ARM64 | 2.939.985 |
| ARMv7 | 2.849.879 |
| x86_64 | 2.989.128 |

Anggaran 40 MB per ABI terpenuhi. Periksa ulang setiap versi. Selisih ukuran akibat Rust belum diukur melalui build pembanding.

APK universal yang ditandatangani, emulator Android 15 RAM 2 GB, sampel sekitar sembilan detik setelah membuka Beranda memberi PSS 50.954 KiB (49,8 MiB). Angka ini tidak bisa langsung dibandingkan dengan debug karena waktu pengambilan dan optimasi berbeda. [Bukti](https://github.com/vickvam/LumiTube/actions/runs/51965091446)
