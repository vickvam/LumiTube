# Aliran aplikasi

MainActivity dan Compose mengamati Studio (AndroidViewModel). Satu ExoPlayer melayani detail, klip, mini dan PiP. Audio focus, headset dan jeda saat onStop dikelola oleh Media3 dan Activity. Perubahan profil Coil tidak menyentuh ExoPlayer.

Catalog mengimplementasikan Provider untuk pencarian NASA dan resolusi MP4/SRT. Permintaan halaman 24 item dibatasi 480 hasil. Koneksi OkHttp dibatasi waktu. Pembatalan coroutine mencegah hasil lama mengganti UI, tetapi panggilan sinkron masih bisa menyelesaikan transfer. URL media langsung berbasis HTTPS tidak masuk histori.

DataStore menyimpan preferensi. SharedPreferences menyimpan koleksi JSON, histori 200 entri dan halaman awal. Migrasikan ke Room dengan pengujian kompatibilitas sebelum memperbesar kapasitas. Hindari memuat semua data saat startup. Kotlin memanggil JNI satu kali per filter koleksi besar dari coroutine background.

Releases membaca daftar rilis GitHub, membandingkan tiga komponen SemVer dan memilih APK universal. Periksa origin, nama, ukuran, digest SHA-256, ID, versi dan sertifikat sebelum FileProvider menyerahkan APK ke pemasang Android. Sesi unduhan masih mengikuti halaman pengaturan.
