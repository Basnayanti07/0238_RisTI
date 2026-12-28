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
| Registrasi dengan konfirmasi password | Mahasiswa | ✅ Selesai |
| Login, cek sesi, dan tampilkan/sembunyikan password | Semua | ✅ Selesai |
| Perbarui sesi otomatis (refresh token) | Semua | ✅ Selesai |
| Keluar | Semua | ✅ Selesai |
| Navigasi menu per peran | Semua | ✅ Selesai |
| Mencari dan menyaring karya (Beranda) | Mahasiswa, Reviewer | ✅ Selesai |
| Detail karya dan unduh PDF | Mahasiswa, Reviewer | ✅ Selesai |
| Karya Saya (unggah, ubah, hapus, cari) | Mahasiswa | ✅ Selesai |
| Koleksi (simpan, catatan, hapus, cari) | Mahasiswa | ✅ Selesai |
| Profil dan riwayat bacaan (file lokal) | Mahasiswa | ✅ Selesai |
| Review karya (double blind) dan lihat PDF | Reviewer | ✅ Selesai |
| Dashboard | Admin | ✅ Selesai |
| Data Master (Universitas, Reviewer, Kategori, Jenis Karya) | Admin | ✅ Selesai |
| Karya Pilihan (banner Beranda) | Admin | ✅ Selesai |
| Validasi isian di semua form | Semua | ✅ Selesai |

## Teknologi

- Kotlin, Jetpack Compose, Material 3 (minSdk 24)
- Navigation Compose
- MVVM dengan ViewModel dan StateFlow
- Retrofit, OkHttp, Kotlinx Serialization, Kotlin Coroutines
- DataStore Preferences (token dan data pengguna)
- Penyimpanan file lokal: riwayat (JSON) dan berkas PDF, ditampilkan dengan PdfRenderer

## Validasi Form

Aturan yang sama diperiksa di aplikasi (pesan langsung di bawah kolom) dan di server (karena request bisa dikirim tanpa aplikasi).

| Isian | Aturan |
|---|---|
| Nama mahasiswa dan reviewer | Hanya huruf, spasi, titik, koma, apostrof, strip; minimal 3 huruf (reviewer boleh bergelar) |
| NIM, NIDN, kode PT | Hanya angka: maksimal 11, tepat 10, dan tepat 6 digit |
| Email | Format email, maksimal 100 karakter |
| Password | 8–72 karakter, ditambah kolom ulangi password saat mendaftar dan menambah reviewer |
| Judul karya | 10–255 karakter, minimal 5 huruf |
| Abstrak | Minimal 50 karakter dan 25 huruf |
| Tahun | 1901 sampai tahun berjalan |
| Kategori, jenis karya, kota | Hanya huruf, minimal 3 huruf |
| Nama universitas, label banner | Huruf, angka, dan tanda baca umum, tanpa simbol seperti @ # $; minimal 3 huruf |
| Singkatan universitas | 2–20 huruf/angka tanpa spasi, tidak boleh sama dengan universitas lain |
| Alasan penolakan | Minimal 10 karakter dan 5 huruf |
| Catatan koleksi | Boleh kosong; jika diisi minimal 3 huruf |
| Form ubah | Tombol simpan hanya aktif jika ada data yang berubah |

## Repositori Terkait

Backend REST API (PHP + MySQL): [0238_API_RisTI](https://github.com/Basnayanti07/0238_API_RisTI)

## Cara Menjalankan

1. Jalankan backend terlebih dahulu sesuai README repo `0238_API_RisTI` (XAMPP: Apache + MySQL).
2. Clone repo ini, lalu buka foldernya di Android Studio.
3. Tunggu Gradle Sync selesai, lalu jalankan di emulator.
4. Aplikasi mengakses API melalui `http://10.0.2.2/0238_API_RisTI/` (alamat localhost komputer dari emulator), diatur di `repositori/ContainerApp.kt`.
5. Untuk HP fisik, HP dan laptop harus berada di Wi-Fi yang sama, dan `baseUrl` diganti sementara dengan IP laptop (cek dengan `ipconfig`).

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
- **Beranda** (`9e404a5`, `868e724`, `d267ec2`, `4fd237a`, `9b1dfd8`, `d9863aa`): banner karya pilihan, pencarian judul atau penulis, filter universitas, jenis, dan kategori (REQ-12..16).
- **Detail karya** (`bb7c561`, `0c56dda`, `2979289`, `e03b666`, `b900a9f`): detail tanpa identitas reviewer, unduh PDF, dan riwayat bacaan ke file JSON (REQ-17..21).
- **Karya Saya** (`625f717`, `09cfb2f`, `6b66dcf`, `20c2013`, `4f4fd3b`, `6330299`, `4afae80`): daftar beserta status dan catatan reviewer, unggah PDF maksimal 10 MB, ubah, hapus, dan cari (REQ-22..29).
- **Review** (`62baa96`, `3f8001f`, `5e85fa0`, `b974100`, `1ee5b49`, `7f2e624`, `0ae86f0`): tab per status, Setujui, Tolak dengan alasan, dan baca PDF di dalam aplikasi dengan PdfRenderer (REQ-37..41).
- **Koleksi dan Profil** (`7fab314`, `84bf8c9`, `0d9d36a`, `2d477c8`, `ce9f528`, `670552b`, `6ddcf4d`, `a30dc32`): simpan dari Detail, catatan pribadi, hapus, cari, data akun, dan lima riwayat terakhir (REQ-30..36).
- **Penyesuaian SRS 4.1** (`58dfac0`, `2076ecf`, `4c7d414`, `4c4e9cd`, `54df727`): kartu Karya Saya tidak membuka Detail, asal penulis "TI" dan singkatan universitas, ikon sesuai jenis karya, PDF di `filesDir`, serta form karya sebagai bottom sheet.

### Minggu 4 (25 – 31 Desember 2026)

- **Admin** (`aab1bcf`, `f8097c1`, `9d503d0`, `3cb3d29`, `b6f037e`, `c7144e6`, `26c6ccf`, `69aa657`, `9d2b435`, `1dfda2a`): Dashboard ringkasan data, Data Master dengan tab Universitas, Reviewer, Kategori, dan Jenis Karya, serta Karya Pilihan dengan lima warna banner. Satu komponen KelolaData dipakai bersama oleh semua halaman kelola data (REQ-42..64).
- **Validasi form** (`f475ab4`, `fbd98d4`, `1e15042`, `0eb4e94`, `6bb60d8`, `85b45ee`, `32a0442`, `bba5baa`, `70ef9a9`, `27fcfa4`): aturan validasi bersama yang sama dengan server, ikon tampilkan/sembunyikan dan konfirmasi password, pesan error di bawah kolom, serta tombol simpan yang hanya aktif bila ada perubahan.
- **Dokumentasi**: README status fitur, aturan validasi, dan progres minggu 3–4.