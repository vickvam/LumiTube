# LumiTube • Flow into your world.

Spesifikasi kerja 26 Desember 2026. Dokumen ini merangkum mandat produk dalam 40 bagian. Dokumen ini tidak menunjukkan status implementasi. Lihat PROJECT_STATUS.md dan TEST_CASES.csv untuk bukti. Semua nilai desain adalah target awal yang harus disesuaikan setelah pengujian.

## 1. Visi
Aplikasi native Android Indonesia dan Inggris untuk menemukan, mencari, menonton dan mengelola video nyata. Gunakan YouTube Android 21.51.370 sebagai referensi interaksi, bukan sumber kode atau aset. Identitas Liquid Blue orisinal dengan dua logo yang disediakan. Nyaman satu tangan pada perangkat terbatas. Tanpa data palsu atau kontrol mati.

## 2. Pelaksanaan
Pelajari proyek sebelum mengubah. Kerjakan arsitektur, Kotlin, Rust, pemutar, desain, interaksi, performa, keamanan, pengujian dan operasi rilis sampai hasil dapat dipakai. Tangani akar masalah dan regresi. Lanjutkan bagian independen jika terhambat. Jangan menghapus fitur untuk meloloskan build. Lapor hasil nyata dalam bahasa Indonesia.

## 3. Lingkungan
Pengembangan melalui vickvam/LumiTube publik, GitHub Actions, emulator dan Releases. Pemilik hanya memakai HP Android. Tidak mengharuskan PC, coding, debug atau pemasangan Android Studio. Utamakan teknologi terbuka dan gratis tanpa server berbayar. Verifikasi kuota dan ketentuan sebelum memakai layanan. Jangan minta rahasia lewat chat.

## 4. Urutan prioritas
Playback stabil, kelancaran HP entry-level, navigasi, kelengkapan, RAM, CPU/GPU, baterai/jaringan, Liquid Blue, animasi, pemeliharaan. Optimalkan efek yang menghambat.

## 5. Teknologi
Android 8+ bila memungkinkan. Kotlin, Compose Material 3, Media3, MVVM, Coroutines, StateFlow, SharedFlow, Room, DataStore, Paging 3, Coil, Retrofit/Ktor/OkHttp, Navigation Compose, Hilt/Koin dan WorkManager sesuai manfaat. NDK, JNI atau UniFFI, cargo-ndk dan Actions. Versi stabil kompatibel dan dependensi hemat.

## 6. Kotlin dan Rust
Kotlin menangani UI, sistem, lifecycle, database, gestur, izin, PiP, autentikasi, notifikasi, player. Rust menangani minimal satu operasi batch nyata. Kandidat meliputi indeks, ranking, filter, metadata, rekomendasi, deduplikasi, subtitle, transkrip, chapters, histori, playlist dan cache. Benchmark terhadap Kotlin sebelum ekspansi. Gunakan decoder sistem. Batasi salinan, hindari panggilan per frame, kerja berat di luar UI, tangani panic, error dan kepemilikan memori. Uji ABI, halaman 16 KB, ukuran, memori native, LTO dan simpan simbol terpisah.

## 7. Struktur
Pisahkan app, domain, provider, repository, model, jaringan, database, preferensi, navigasi, desain, player, performa, Rust dan fitur secara proporsional. State tunggal, injeksi dependensi, komponen terfokus, string resource, error terpusat dan tes terpisah.

## 8. Sumber
Buktikan streaming sebelum memperluas UI. Utamakan YouTube jika melalui Data API, OAuth dan pemutar embed resmi yang memenuhi syarat. Jangan ekstrak stream atau menutup kontrol wajib. Media3 hanya untuk MP4/HLS/DASH yang diizinkan. Matriks kemampuan per provider untuk video, pencarian, channel, komentar, playlist, rekomendasi, playback, akun, subtitle dan Shorts. Periksa kualitas, kecepatan, bahasa, transkrip, PiP, langganan, autoplay, seeking, preview, kuota, server dan batas regional. Bedakan data lokal dan sinkronisasi.

## 9. Liquid Blue
Inspirasi air, kristal, gelombang, cahaya dan kedalaman laut. Thumbnail tetap dominan. Hindari efek berat, latar ramai, kartu bertumpuk dan animasi tanpa henti. Crystal Water F8FCFF/EDF7FF/FFFFFF/E5F4FF/C9F1FF/53D9F9/38BDF8/1677F2/1254C8/10233E/536B83/DDECF6/D92D20. Deep Ocean 070F1C/0B1728/102138/162D47/65E4FF/54BFFF/398BFF/F0F8FF/9BB4CD/203954. AMOLED 000000/080F18/101C2B/F4F8FF. Gradasi utama 68E5FF–29B6F6–1677F2, dalam 1677F2–1254C8–082C76, kristal EAFBFF–D9F3FF–C9E7FF, gelap 112B48–0D2038–070F1C. Font sistem atau Roboto/Inter. Judul layar 22–24sp, seksi 18–20, kartu 15–16, teks kecil 12–14, durasi 11–12. Ritme 4dp, margin 12–16, ikon 20–24, area sentuh 48, bar 52–56 dan 56–68 ditambah inset. Radius 8–24, avatar 32–80. Adaptif tablet, foldable, layar kecil dan font besar. Komponen Lumi reusable untuk bar, chip, kartu, panel, avatar, daftar, player, switch, dialog, loading, pesan dan pemulihan.

## 10. Logo
Gabungkan tetes air, play, cahaya aqua dan laut. Gunakan logo persegi dan bulat kiriman, launcher adaptif, lapisan background, foreground, monokrom, splash, wordmark horizontal terang dan gelap, favicon bila perlu.

## 11. Startup
Splash sistem tanpa jeda buatan. Muat preferensi dan cache lebih dahulu. Perbarui jaringan asinkron dengan indikator seperlunya. Tanpa onboarding panjang.

## 12. Navigasi
Beranda, Shorts, Subscription, Anda. Ikon dan label, indikator pill mengalir, scroll dan riwayat tiap tab terjaga. Ketuk ulang ke atas lalu refresh sengaja. Top bar logo, notifikasi, cari, suara, menghilang saat turun. Back menutup keyboard, dialog, popup, balasan, sheet, kunci, fullscreen, zoom, player ke mini, halaman, tab ke Beranda, launcher. Dukungan predictive back.

## 13. Beranda
Kategori horizontal mengikuti provider, aktif gradasi. Semua, topik populer, baru, belum ditonton dan Jelajah. LazyColumn dan Paging, kartu 16:9, durasi, progres, avatar, judul 2–3 baris, channel, tayangan dan usia. Rak Shorts, rekomendasi, menu kontekstual simpan, salin, bagikan, sembunyikan, blokir rekomendasi, informasi, hapus histori dan urungkan. Preview satu video tanpa suara saat 65% terlihat stabil 500–900 ms, hormati penghemat data, mini, scroll dan Mode Ringan. Muat lanjut, pull refresh, retry, deduplikasi, kembali atas tanpa perpindahan tak diminta.

## 14. Pencarian
Fokus otomatis, kembali, hapus dan dikte resmi. Penjelasan izin, coba ulang, hasil bisa diedit, kegagalan layanan dan suara kosong. Histori terbaru unik, isi tanpa mencari lewat panah, hapus dengan konfirmasi. Debounce 250–350 ms dan batalkan permintaan lama. Filter relevansi, tanggal, tayangan, rating, satu jam sampai setahun, jenis video/Shorts/channel/playlist/film, durasi di bawah 4, 4–20, di atas 20 menit, HD/4K/subtitle/Creative Commons/360. Reset, Terapkan, simpan sesi. Bedakan kosong, offline, kuota, loading dan server.

## 15. Player
Player adaptif di atas judul, metadata, channel, tindakan, komentar dan rekomendasi. Overlay hitam transparan, previous/play/next, subtitle, pengaturan, autoplay, waktu, buffer, chapters dan fullscreen. Tap mengatur visibilitas, fade 150–200 ms, hilang setelah 3 detik kecuali jeda, menu atau seeking. Double tap kiri/kanan pada 35% tepi untuk ±5/10/15/20/30/60 detik, default 10, akumulasi dan batas. Tahan 400–500 ms 2× dengan haptic lalu pulihkan. Seekbar tiga lapis, timestamp, preview bila tersedia, tarik ke atas lebih presisi. Fullscreen tanpa reload, hormati orientasi dan cutout. Pinch, pan, Fit/Fill dan reset. Kualitas otomatis, tinggi, hemat dan resolusi tersedia beserta fps, bedakan permintaan dan aktual. Kecepatan 0,25–2× interval 0,25, ingat pilihan. Subtitle bahasa, terjemahan, ukuran, warna, latar, transparansi dan sinkron. Trek audio, autoplay dengan hitung mundur dan batal, loop, timer, kunci, ambient, info teknis, resume, buffering dan audio focus.

## 16. Mini dan PiP
Transisi mengikuti jari, mini 40–48% lebar di atas navigasi, radius 12–16dp, play/pause, tutup, expand, progres. Drag, snap, swipe untuk menutup, pinch resize jika mungkin. Tutup menyimpan posisi dan melepas resource. PiP sistem saat meninggalkan video aktif, jaga rasio dan posisi. Tanpa mini bersamaan atau audio tersembunyi.

## 17. Detail
Judul membuka deskripsi independen dengan tanggal, hashtag, tautan, timestamp dan chapters. Avatar, jumlah subscriber, langganan dan lonceng. Tombol pill like/dislike, simpan, nanti, Android Sharesheet dan salin termasuk timestamp jika ada. Transkrip dapat dicari, disorot dan diketuk, auto-scroll berhenti saat scroll manual.

## 18. Komentar
Hanya baca. Preview, jumlah, avatar, panel bawah dengan handle, header tetap, urut teratas/terbaru, suka, balasan, kreator, sematan, baca lebih, terjemahan dan timestamp. Balasan berhalaman di panel sama dengan posisi terjaga. Swipe naik memperluas sebelum menggulir, turun menggulir ke atas sebelum memperkecil atau menutup. Hindari mengganti Shorts.

## 19. Shorts
VerticalPager fullscreen satu video aktif. Swipe snap 20–30% atau fling. Tap jeda, double like, tahan 2×, loop dan progress. Overlay kanan aksi dan bawah judul, channel, audio, hashtag. Batasi preload satu atau dua, thumbnail sampai siap, batalkan item lewat, hentikan decoding tersembunyi. Panel komentar, kualitas, subtitle, simpan dan tampilan bersih. Detail audio dan grid tiga kolom dengan posisi terjaga jika tersedia.

## 20. Channel
Banner, avatar, nama, handle, statistik, deskripsi, tautan, ikuti, tab sticky Beranda/Video/Shorts/Playlist/Komunitas baca. Swipe antartab, simpan scroll. Video terbaru, populer, terlama. Shorts tiga kolom. Playlist dengan jumlah dan putar. Detail negara, tanggal bergabung dan bagikan. Tanpa pencarian dalam channel.

## 21. Subscription
Ikuti gratis secara lokal jika akun tidak tersedia. Daftar avatar, semua channel, tanda baru, filter channel dan belum ditonton, urutan alfabet dan aktivitas. Pilihan lonceng semua, personal bila didukung atau mati. Simpan permanen dan bedakan dari akun.

## 22. Anda
Header gelombang, avatar, nama, handle, akun, pengaturan, samaran, histori horizontal, koleksi, nanti, disukai dan waktu menonton. Tamu dapat menggunakan fitur lokal. Samaran tanpa histori baru atau rekomendasi pribadi, bersihkan sesi sementara dan jelaskan batas privasi eksternal.

## 23. Koleksi
Room untuk histori per hari, pencarian, kategori, jeda, hapus, progres dan resume. Histori pencarian unik. Playlist privat buat, deskripsi, ganti nama, hapus, tambah, pindah, urutkan, acak, repeat, putar semua. Drag dengan haptic dan auto-scroll tepi, tombol alternatif dan rollback. Tonton nanti manual atau tanggal, filter selesai dan bersihkan dengan konfirmasi. Like lokal tidak mengubah statistik publik.

## 24. Notifikasi
Inbox, badge, waktu, thumbnail, filter, dibaca, tandai semua dan navigasi. Preferensi per channel dengan izin Android dan WorkManager hemat polling.

## 25. Pengaturan
Umum, bahasa, wilayah, terbatas, tampilan, performa, playback, orientasi, PiP, jaringan seluler/Wi-Fi, resolusi, subtitle, hemat data, cache, waktu, privasi, aksesibilitas dan tentang. Pengingat istirahat dan tidur aktual, tunda, lanjut, ubah, statistik harian dan mingguan. TalkBack, font sistem, kontras, kurangi gerak. Hapus cache tidak menghapus playlist. Versi, build, changelog, lisensi dan Cek update.

## 26. Mode Ringan
Satu switch manual Pengaturan → Performa → Mode Ringan. OFF normal default, ON ringan, disimpan DataStore, berlaku langsung dan bertahan saat upgrade. Jangan hilangkan posisi, state, data, kualitas atau fungsi dan jangan menimpa preferensi asal. Terpisah dari penghemat data. Profil terpusat mengendalikan animasi, blur, ambient, partikel, skeleton, preview, cache, decode, preload dan player. Ringan memakai gradasi statis, efek sederhana, tanpa preview/blur, batasi cache, minimal preload dan satu player. Bandingkan RAM, native, CPU, GPU, frame, jank, startup, scrolling, Shorts, playback dan baterai dalam kondisi identik. Tanpa klaim sebelum ada angka.

## 27. Gestur
Prioritas dialog/popup, sheet, multitouch, seekbar/kontrol, drag, tahan, double, single, scroll. Gunakan slop, kecepatan, arah, cancellation dan nested scroll. Pinch mengalahkan fullscreen, pan saat zoom. Drag seekbar tidak menggulir, double bukan dua single, lepas tahan tidak menjeda. Sediakan alternatif tombol, hormati sistem.

## 28. Motion
Respons tombol 80–120 ms, chip 150–200, fade 150–200, ikon 120–180, halaman 220–300, kembali 180–250, sheet/fullscreen/mini 250–350, like 250–400, Shorts 200–350, snackbar 180–250, skeleton 150–250. Ripple air, flow indicator, tetesan loading, pull refresh, thumbnail ke player dan mini, haptic dan urungkan. Semua dapat dibatalkan dan hormati reduce motion.

## 29. State visual
Skeleton beranda, channel, komentar dan Shorts dengan shimmer ringan atau statis. Pesan khusus offline, lambat, timeout, server, kuota, privat, hilang, login, teks, komentar, database, autentikasi, player dan JNI. Ikon, penjelasan, retry dan keadaan kosong yang relevan tanpa stack trace.

## 30. Lifecycle
Initial, loading, success, empty, error, refreshing, loading more, offline, authentication required dan unsupported. Jaga query, filter, tab, video, timestamp, kecepatan, trek, kualitas, mini, komentar, tema dan mode. ViewModel, SavedStateHandle, rememberSaveable dan persistence hemat. Uji rotasi, process death, keyboard, panggilan, headset, perubahan jaringan dan tekanan memori.

## 31. Performa
RAM 2/3/4 GB dan 60 Hz. Target cold start menengah ≤2 detik, low-end ≤3, warm ≤1, respons ≤100 ms. PSS idle ≤100 MB, browsing ≤180, playback ≤250, APK per ABI ≤40 MB. Tanpa crash, audio ganda atau ANR dalam tes. Batasi recomposition, gunakan key stabil, lazy layout, cache gambar, metadata, deduplikasi, backoff, hardware decoder, player reuse, Baseline Profile bila layak. Lepas preload dan sumber cadangan saat tekanan memori, hentikan animasi tersembunyi. R8, resource shrinking dan optimasi Rust.

## 32. Keamanan
HTTPS, validasi URL, izin minimum, autentikasi resmi. Jangan tanam rahasia dalam repo atau APK, jangan log token, unggah histori, gunakan akun pribadi pada emulator publik atau bocorkan screenshot. Lindungi signing key, gunakan Secrets sesuai kebutuhan. Migrasi aman tanpa destructive fallback. Konfirmasi penghapusan lokal.

## 33. Di luar lingkup
Tanpa live, chat, upload, pembuatan Shorts, Remix, kamera, editor, posting, kirim atau balas komentar, Studio, monetisasi, transaksi, membership, Premium, donasi, shopping, casting, remote, pusat bantuan, Data Anda di YouTube, pencarian dalam channel, background tanpa PiP, unduh video, Smart Download dan antrean Premium. Langganan gratis, playlist privat berurutan dan koleksi tetap wajib.

## 34. QA
Minimal 150 kasus dengan ID, fitur, kondisi, langkah, harapan, aktual, perangkat, versi, bukti, status dan kendala. Tes unit/integrasi, cargo test, Clippy, JNI, Compose, UI Automator, Android 14/15 RAM terbatas, lint, screenshot, benchmark dan profiling. Uji mendalam pause/resume, mini, Shorts, komentar, playlist, histori, kualitas, pengingat, toggle dan upgrade. Stress 100 kartu, 50 Shorts, 50 tab, buka-tutup player dan komentar, fullscreen, rotasi, tema, ribuan entri, offline/recovery, process death dan memori rendah. Pisahkan simulasi, nyata, emulator, fisik. Status ✅ penuh, 🟡 sebagian, 🔴 terhambat, ⚪ belum, ❌ gagal, ➖ tidak didukung. Simpan kegagalan dan uji regresi.

## 35. GitHub
Repo publik LumiTube, dokumentasi mobile dan catatan terbaru dahulu. Actions untuk build, tes, lint, emulator, native, APK, benchmark, release dan checksum. Cache aman dan batalkan build usang. ID dan kunci tetap, APK universal, arm64-v8a, armeabi-v7a dan x86_64. Cek update di Pengaturan mengunduh versi lebih baru dari Releases, tampilkan versi, catatan, ukuran, progres, integritas, nanti dan instal dengan persetujuan sistem. SemVer, prarilis otomatis sesudah tes relevan lulus.

## 36. Kontinuitas
Baca AGENTS, PROJECT_STATUS, spesifikasi dan kode sebelum mengubah. Perbarui status tiap tahap, termasuk keputusan, batas, implementasi, hasil, bug, benchmark, Actions, release dan prioritas. Jangan menaruh informasi pribadi.

## 37. Tahap
Analisis dan PoC → fondasi → konten nyata → player → eksplorasi → personalisasi → penyempurnaan → QA dan rilis. Keluarkan APK nyata sedini mungkin. Jangan menunggu seluruh roadmap selesai.

## 38. Penerimaan
Uji alur splash, feed, kategori, pencarian, video, seek, tahan, kualitas, teks, deskripsi, komentar, balasan, mini, channel, tab, fullscreen, playlist, Shorts, histori, Mode Ringan dan lanjut. Nilai kelancaran, fungsi, konsistensi, konsumsi sumber daya, state, keamanan, pemeliharaan dan kemudahan instalasi.

## 39. Laporan
Bahasa Indonesia ringkas. Sertakan versi, implementasi, tes penuh dan sebagian, blocker, perbaikan, benchmark, persentase terpisah berbasis checklist, tautan repo, Actions, APK dan langkah berikut.

## 40. Eksekusi
Bekerja mandiri tanpa konfirmasi rutin sampai APK teruji dapat dipasang dan tautan terverifikasi. Gunakan dua logo yang disediakan. Pelajari Sonavelt dan Flow sebagai referensi pemutar. Hormati ketentuan sumber dan jangan salin kode atau aset. Jaga kualitas Liquid Blue dan fitur utama dalam kedua mode.
