# RisTI (Aplikasi Android)

Aplikasi Android untuk mengunggah, menelusuri, menyimpan, dan me-review karya mahasiswa Teknologi Informasi lintas universitas, dengan review *double-blind*. Dibuat untuk Project Akhir mata kuliah Pengembangan Aplikasi Mobile 2026.

| |                    |
|---|--------------------|
| Nama | Basna Yanti Djakiman |
| NIM | 20240140238        |
| Kelas | C                  |

## Peran Pengguna

| Peran | Menu utama |
|---|---|
| Mahasiswa | Beranda, Karya Saya, Koleksi, Profil |
| Reviewer | Beranda, Review |
| Admin | Dashboard, Data Master (Universitas, Reviewer, Kategori, Jenis Karya), Pilihan |

## Status Fitur

| Fitur | Peran | Status |
|---|---|---|
| Registrasi | Mahasiswa | ✅ Selesai |
| Login dan cek sesi | Semua | ✅ Selesai |
| Perbarui sesi otomatis (refresh token) | Semua | ✅ Selesai |
| Keluar | Semua | ✅ Selesai |
| Navigasi menu per peran | Semua | ✅ Selesai |
| Mencari karya (Beranda) | Mahasiswa, Reviewer | ⏳ Dikerjakan |
| Detail karya dan unduh PDF | Mahasiswa, Reviewer | ⏳ Dikerjakan |
| Karya Saya (unggah, ubah, hapus) | Mahasiswa | ⏳ Dikerjakan |
| Koleksi | Mahasiswa | ⬜ Belum |
| Profil dan riwayat bacaan | Mahasiswa | ⬜ Belum |
| Review karya (double blind) | Reviewer | ⬜ Belum |
| Dashboard | Admin | ⬜ Belum |
| Data Master (Universitas, Reviewer, Kategori, Jenis Karya) | Admin | ⬜ Belum |
| Karya Pilihan | Admin | ⬜ Belum |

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

### Minggu 1 (4 – 10 Desember 2026)

Pengerjaan difokuskan pada backend: skema database, data awal, dan kerangka REST API. Lihat README repo `0238_API_RisTI`.

### Minggu 2 (11 – 17 Desember 2026)

- **Inisialisasi project** (`b783093`, `e3d1c2d`): project Jetpack Compose minSdk 24 dan README kerangka.
- **Konfigurasi** (`dd841d0`, `72462ca`, `58d53d1`, `d85413a`): dependency Navigation, ViewModel, Retrofit, Kotlinx Serialization, OkHttp, DataStore; izin INTERNET; tema Hijau UMY dan lima warna banner.
- **Lapisan data dan jaringan** (`eeff2e0`, `38b2a76`, `a306191`, `6ab902d`, `2142796`, `ba9f56c`): TokenManager (DataStore), model data, ApiService, AuthInterceptor, TokenAuthenticator untuk refresh token otomatis, ContainerApp, dan pesan error dari server.
- **Autentikasi** (`fd83520`, `bb29c7e`, `ba20757`, `d15cab3`, `635f909`, `436ce2c`, `4200908`): RepositoriAuth, rute halaman, Login dan Register dengan dropdown universitas (REQ-01..07).
- **Sesi dan navigasi** (`fc69bac`, `83d138a`): Splash memeriksa sesi tersimpan (REQ-04) dan menu bawah per peran.

### Minggu 3 (18 – 24 Desember 2026)

- **Keluar** (`ad1a0ae`): tombol Keluar di Profil, Review, dan Dashboard; sesi yang berakhir membuka Login tanpa riwayat (REQ-09..11).