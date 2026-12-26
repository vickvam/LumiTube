# Rencana pengujian

[170 skenario](TEST_CASES.csv) memisahkan kondisi awal, aksi, harapan, bukti dan kendala. Setiap baris berbobot sama. Hitung hanya ✅ sebagai lulus penuh. Baris 🟡, ⚪, 🔴, ❌ dan ➖ tetap di penyebut. Gunakan versi dan bukti baru untuk pengujian regresi.

1. Jalankan unit pada JVM, Rust dan Clippy. Periksa ELF setiap ABI dan kemasan 16 KB.
2. Uji emulator API 34 dan 35, 2 GB RAM, tanpa akun. Ambil gambar, laporan memori dan hasil instrumentasi. Streaming memakai video NASA nyata. JNI memakai judul simulasi.
3. Pastikan rilis berasal dari commit yang diuji. Validasi SHA, sertifikat, ukuran dan instalasi. Unduh ulang dari Releases.
4. Sebelum stabil, uji matriks 2/3/4 GB fisik, Wi-Fi putus, mode hemat, stress dan pembaruan di atas versi sebelumnya. Bandingkan kedua profil dengan kualitas dan dataset sama.
