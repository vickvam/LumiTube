# Indeks lokal

Rust edition 2021, jni 0.21, NDK r28c. native.sh memilih linker clang NDK per target dan menjalankan cargo build --locked. Tidak membutuhkan pemasangan cargo-ndk terpisah. Satu string per batch dan satu query dipinjam melalui JNI. Rust membuat String milik sendiri, memfilter dengan AND terurut dan mengembalikan array indeks milik JVM. Tidak menyimpan pointer ke JVM. catch_unwind membatasi panic. Kotlin menangani null atau gagal muat.

Batas eksperimen 500 entri. Bandingkan dengan Kotlin termasuk biaya membentuk input sebelum memperluas. Uji mikro saat ini hanya mengukur data yang sudah disiapkan. LTO dan opt-level s. Simbol tersimpan di target lokal sebelum stripping. Periksa LOAD tiap ABI dan zipalign -P 16. Lihat PERFORMANCE.md.
