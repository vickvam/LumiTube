# Sumber dan batas kemampuan · 26 Des 2026

| Fitur | NASA Image and Video Library | HTTPS langsung berizin | YouTube |
|---|---|---|---|
| Pencarian | /search, media_type=video, page | Tidak | Data API, kredensial dan kuota |
| Playback | MP4 dari daftar aset | Media3 MP4, HLS, DASH | Pemutar resmi saja |
| Kualitas | Varian sesuai aset | Sesuai manifest | Kontrol resmi |
| Teks | SRT bila tersedia | Sesuai trek | Sesuai pemutar |
| PiP, seek, kecepatan | Native jika didukung | Native jika didukung | Tidak diterapkan |
| Channel | Pusat NASA sebagai sumber | Tidak | Data API |
| Shorts, komentar, akun | Tidak ada API sosial | Tidak | Belum diintegrasikan |
| Koleksi, histori | Lokal | Lokal | Tidak disinkronkan |

API pencarian bulan memberi HTTP 200. Daftar aset Go Forward to the Moon menyediakan MP4 dan SRT. Uji kontrol terhadap Big Buck Bunny (Blender Foundation, CC BY 3.0) pada bucket exoplayer-test-media-0 menghasilkan 120 frame dalam 5 detik dengan FFmpeg. Bucket gtv-videos-bucket memberi 403. Uji ini belum memvalidasi Media3.

Referensi [NASA](https://images.nasa.gov/docs/images.nasa.gov_api_docs.pdf), [pedoman media](https://www.nasa.gov/nasa-brand-center/images-and-media/), [YouTube](https://developers.google.com/youtube/iframe_api_reference), [kuota](https://developers.google.com/youtube/v3/determine_quota_cost). Hak pihak ketiga tetap berlaku. Tidak ada dukungan resmi NASA untuk aplikasi ini. Jangan gunakan ekstraksi stream.
