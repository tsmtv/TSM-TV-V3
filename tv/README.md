# TSM-TV Downloader Grid v1.2

Grid 4 kolom, katalog otomatis Blogger, navigasi remote TV.

- URL berakhiran `.apk`: unduhan menggunakan Android DownloadManager, progres persen/KB, tombol Install setelah berhasil, dengan persetujuan installer Android TV.
- URL MediaFire/halaman lain: buka browser; unduhan dari browser belum masuk ke progres internal dan pemasangan dilakukan lewat pengelola berkas.
- Hanya 100 postingan terbaru diperiksa. Setiap postingan menggunakan tautan APK/MediaFire pertama yang terdeteksi.
- Belum diuji pada perangkat Android TV atau GitHub Actions. Gunakan APK dari sumber terpercaya.

## Build lewat GitHub
Upload isi folder `tv` ke root repository (termasuk `.github`), lalu Actions > Build Android TV APK > Run workflow. Download artifact setelah build berhasil. Ini debug APK untuk pengujian.
