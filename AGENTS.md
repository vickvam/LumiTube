# Melanjutkan LumiTube

1. Baca PROJECT_STATUS, MASTER_SPEC, KNOWN_ISSUES, ARCHITECTURE, TEST_RESULTS serta commit dan Actions terbaru. Bandingkan laporan dengan kode aktual sebelum mengubah.
2. Pertahankan id.lumitube, minSdk 26, versi yang meningkat, signing identity dan nama aset update. Jangan regenerasi kunci untuk pembaruan. Jangan taruh kunci atau kredensial di Git. Gunakan penandatanganan privat yang sama.
3. Kotlin untuk UI, lifecycle dan Media3. Rust hanya batch setelah uji komparatif. Pisahkan tanggung jawab, jangan menambah player aktif kedua. Hindari data contoh dalam produksi. Jangan ekstrak stream YouTube. Identitas Liquid Blue berlaku dalam dua profil. Jaga state dan alternatif tombol gestur. Migrasikan preferensi dan histori tanpa reset.
4. JDK 17, SDK 35, NDK 28.2.13676358, Gradle 8.11.1. Pasang target Rust aarch64-linux-android, armv7-linux-androideabi dan x86_64-linux-android. Jalankan cargo test dan cargo clippy -- -D warnings di rust-core, bash native.sh di root, lalu gradle testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug assembleRelease. Gunakan connectedDebugAndroidTest pada perangkat atau workflow Android API 34 dan 35.
5. Periksa screenshot, results, benchmark, memory, log dan SHA sumber. Jangan lewati tes gagal. tools/package.py membentuk paket dari artifact unsigned dan menyertakan tanda tangan publik yang disiapkan di lingkungan privat. Jangan masukkan vault di repo. Perbarui nama versi pada skrip dan workflow, buat record untuk run sukses, verifikasi byte ulang lalu gunakan Verified prerelease. Pastikan unduhan identik. Dokumentasikan hasil, tanggal, perubahan, kendala dan langkah selanjutnya.

### Verifikasi identitas

Sertifikat rilis SHA-256 untuk 0.1.0 adalah `d22bb3929763c5c5badad51c15dcde87ce81fa3841956d893daa2f3d95baf205`. Verifikasi menggunakan apksigner verify --print-certs. Jangan samakan sidik jari sertifikat dengan SHA-256 berkas. Proses lokal memakai direktori privat di luar Git. Simpan material penandatanganan di penyimpanan rahasia yang disetujui pemilik. Jangan mengirimnya melalui chat atau artefak Actions. Rekaman release/*.json hanya berisi blok tanda tangan publik dan checksum, tidak bisa dipakai menandatangani versi baru.

Sesudah versi berikutnya tersedia, sesuaikan pemeriksaan tools/installed.py dan .github/workflows/installed.yml agar memeriksa unduhan dari versi sebelumnya, mempertahankan tes kondisi versi terbaru, serta memeriksa data sesudah pemasangan.
