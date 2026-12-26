# TSM-TV App Store v1.3 - prototipe

## Upload dari komputer/HP
Upload isi folder paket ini ke **akar** repository GitHub `tsmtv/TSM-TV-V3` pada branch `main`, dengan struktur `.github/`, `catalog/`, `tv/`. **Jangan upload folder `tsm` sebagai satu folder tambahan.** Pastikan `catalog/apps.json` bisa dibuka pada `https://raw.githubusercontent.com/tsmtv/TSM-TV-V3/main/catalog/apps.json`.

Untuk keamanan, buat branch uji terlebih dahulu jika ingin menjaga main. Namun, versi aplikasi ini membaca katalog dari `main`, sehingga file `catalog/apps.json` perlu tersedia di main sebelum pengujian.

Build: Actions > Build TSM-TV Store APK > Run workflow. Artifact: `TSM-TV-Store-v1.3`. Jika ada workflow lama, gunakan workflow baru ini. Hasil debug APK belum diuji build atau perangkat.

## Batasan
- Kartu menampilkan ikon fallback `APK`, karena URL ikon asli belum diberikan.
- Unduhan menggunakan DownloadManager, tombol Install muncul setelah berhasil, lalu installer Android meminta persetujuan.
- Prototipe belum memverifikasi SHA-256 maupun isi APK setelah download. Gunakan hanya APK yang Anda berhak distribusikan dan percayai.
- URL GitHub Releases bisa mengalihkan ke host lain; pastikan Android TV memiliki akses internet.
- Progres mungkin hanya menampilkan KB jika server tidak memberi ukuran file.
- Debug APK memakai tanda tangan debug, sehingga upgrade dari build debug sebelumnya bisa memerlukan uninstall jika kunci berbeda.
