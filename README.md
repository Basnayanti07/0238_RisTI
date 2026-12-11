# RisTI (Aplikasi Android)

Aplikasi Android untuk mengunggah, menelusuri, menyimpan, dan me-review karya mahasiswa Teknologi Informasi lintas universitas, dengan review *double-blind*. Dibuat untuk Project Akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

| |                        |
|---|------------------------|
| Nama | _Basna Yanti Djakiman_ |
| NIM | _20240140238_          |
| Kelas | _C_                    |

## Peran Pengguna

| Peran | Menu utama |
|---|---|
| Mahasiswa | Beranda, Karya Saya, Koleksi, Profil |
| Reviewer | Beranda, Review |
| Admin | Dashboard, Data Master (Universitas, Reviewer, Kategori, Jenis Karya), Pilihan |

## Teknologi

- Kotlin, Jetpack Compose, Material 3 (minSdk 24)
- Navigation Compose
- MVVM dengan ViewModel dan StateFlow
- Retrofit, OkHttp, Kotlinx Serialization, Kotlin Coroutines
- DataStore Preferences (token dan data pengguna)
- Penyimpanan file lokal: riwayat (JSON) dan berkas PDF, ditampilkan dengan PdfRenderer

## Repositori Terkait

Backend REST API (PHP + MySQL): [0238_API_RisTI](https://github.com/Basnayanti07/0238_API_RisTI)

## Cara Menjalankan

1. Jalankan backend terlebih dahulu sesuai README repo `0238_API_RisTI` (XAMPP: Apache + MySQL).
2. Clone repo ini, lalu buka foldernya di Android Studio.
3. Tunggu Gradle Sync selesai, lalu jalankan di emulator.
4. Aplikasi mengakses API melalui `http://10.0.2.2/` (alamat localhost komputer dari emulator).

## Progres Mingguan

### Minggu 1 (4–10 Desember 2026)

Pengerjaan difokuskan pada backend (skema database, seed, kerangka REST API). Lihat README repo `0238_API_RisTI`.

### Minggu 2 (11–14 Desember 2026)

| Commit | Keterangan |
|---|---|
| `b783093` | Inisialisasi project Android (Jetpack Compose, minSdk 24) |