package com.example.risti.viewmodel

import android.util.Patterns

/**
 * Aturan validasi isian yang dipakai beberapa ViewModel.
 *
 * Aturannya sama dengan helpers/Validasi.php di RisTI API. Di aplikasi, validasi memberi pesan
 * langsung di bawah kolom; di server, aturan yang sama diperiksa lagi karena request bisa
 * dikirim tanpa aplikasi.
 */
object Validasi {

    // Batas panjang sesuai Kamus Data (SRS Appendix B).
    const val MAKS_NAMA = 100
    const val MAKS_EMAIL = 100
    const val MIN_PASSWORD = 8

    /** bcrypt hanya memakai 72 byte pertama, jadi password yang lebih panjang ditolak. */
    const val MAKS_PASSWORD = 72
    const val MAKS_NIM = 11
    const val MIN_JUDUL = 10
    const val MAKS_JUDUL = 255
    const val MIN_ABSTRAK = 50
    const val MAKS_NAMA_UNIVERSITAS = 150
    const val MAKS_SINGKATAN = 20
    const val MAKS_KOTA = 50
    const val MAKS_KATEGORI = 50
    const val MAKS_JENIS_KARYA = 30
    const val MAKS_LABEL = 50

    // Jumlah huruf minimal agar isian bermakna (angka, spasi, dan simbol tidak dihitung).
    const val MIN_HURUF_NAMA = 3
    const val MIN_HURUF_JUDUL = 5
    const val MIN_HURUF_ABSTRAK = 25
    const val MIN_HURUF_ALASAN = 5
    const val MIN_HURUF_CATATAN = 3

    private val polaHuruf = Regex("\\p{L}")
    private val polaNamaOrang = Regex("^\\p{L}[\\p{L} .,'\\-]*$")
    private val polaSingkatan = Regex("^[A-Za-z0-9]{2,20}$")
    private val polaNamaHuruf = Regex("^\\p{L}[\\p{L} .,'&()/\\-]*$")
    private val polaNamaData = Regex("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,'&()/\\-]*$")
    private val polaSpasi = Regex("\\s+")

    /** Spasi di awal/akhir dibuang dan spasi berlebih di tengah dijadikan satu. */
    fun rapikan(teks: String): String = teks.trim().replace(polaSpasi, " ")

    /** Teks harus mengandung minimal satu huruf, sehingga "!!!" atau "12345" ditolak. */
    fun adaHuruf(teks: String): Boolean = polaHuruf.containsMatchIn(teks)

    /** Jumlah huruf di dalam teks; angka, spasi, dan simbol tidak dihitung. */
    fun jumlahHuruf(teks: String): Int = polaHuruf.findAll(teks).count()

    /**
     * Nama data (kategori, jenis karya, nama universitas, kota, label banner): diawali huruf atau angka,
     * hanya huruf, angka, spasi, dan tanda . , ' - & ( ) /, minimal 3 huruf.
     * Contoh diterima: "UI/UX", "Universitas 17 Agustus 1945". Ditolak: "q", "sapi@", "@!@!@".
     */
    fun namaData(teks: String): Boolean = polaNamaData.matches(teks) && jumlahHuruf(teks) >= MIN_HURUF_NAMA

    /**
     * Nama tanpa angka untuk kategori, jenis karya, dan kota: hanya huruf, spasi, dan tanda . , ' - & ( ) /,
     * minimal 3 huruf. Contoh diterima: "UI/UX". Ditolak: "api1", "Jurnal2".
     */
    fun namaHuruf(teks: String): Boolean = polaNamaHuruf.matches(teks) && jumlahHuruf(teks) >= MIN_HURUF_NAMA

    /**
     * Nama orang: diawali huruf, hanya huruf, spasi, titik, koma, apostrof, dan strip
     * (untuk gelar seperti "Dr. Ahmad, M.Kom." atau nama "Nur'aini"), minimal 3 huruf.
     */
    fun namaOrang(nama: String): Boolean =
        polaNamaOrang.matches(nama) && jumlahHuruf(nama) >= MIN_HURUF_NAMA

    /** Singkatan universitas: huruf dan angka tanpa spasi atau simbol, contoh UMY. */
    fun singkatan(teks: String): Boolean = polaSingkatan.matches(teks) && adaHuruf(teks)

    fun email(teks: String): Boolean =
        teks.length <= MAKS_EMAIL && Patterns.EMAIL_ADDRESS.matcher(teks).matches()

    fun hanyaAngka(teks: String): Boolean = teks.isNotEmpty() && teks.all { it in '0'..'9' }

    /** Pesan untuk kolom nama orang, atau null jika valid. */
    fun pesanNama(nama: String): String? = when {
        nama.isEmpty() -> "Nama wajib diisi"
        nama.length > MAKS_NAMA -> "Nama maksimal $MAKS_NAMA karakter"
        !namaOrang(nama) -> "Nama hanya boleh berisi huruf, minimal 3 huruf"
        else -> null
    }

    /** Pesan untuk kolom email, atau null jika valid. */
    fun pesanEmail(email: String): String? = when {
        email.isEmpty() -> "Email wajib diisi"
        !email(email) -> "Format email tidak valid"
        else -> null
    }

    /**
     * Pesan untuk kolom password, atau null jika valid.
     * wajib = false dipakai saat mengubah reviewer: password kosong berarti tidak diganti.
     */
    fun pesanPassword(password: String, wajib: Boolean = true): String? = when {
        password.isEmpty() -> if (wajib) "Password wajib diisi" else null
        password.length < MIN_PASSWORD -> "Password minimal $MIN_PASSWORD karakter"
        password.length > MAKS_PASSWORD -> "Password maksimal $MAKS_PASSWORD karakter"
        else -> null
    }

    /** Pesan untuk konfirmasi password, atau null jika sama dengan password. */
    fun pesanKonfirmasi(password: String, konfirmasi: String): String? = when {
        password.isEmpty() -> null
        konfirmasi.isEmpty() -> "Ulangi password"
        konfirmasi != password -> "Konfirmasi password tidak sama"
        else -> null
    }

    /**
     * Pesan untuk teks bebas (judul, abstrak, alasan) yang boleh memakai tanda baca,
     * dengan batas panjang dan jumlah huruf minimal; null jika valid.
     */
    fun pesanTeks(teks: String, namaKolom: String, maks: Int, min: Int = 1, minHuruf: Int = 1): String? = when {
        teks.isEmpty() -> "$namaKolom wajib diisi"
        teks.length < min -> "$namaKolom minimal $min karakter"
        teks.length > maks -> "$namaKolom maksimal $maks karakter"
        jumlahHuruf(teks) < minHuruf -> "$namaKolom minimal berisi $minHuruf huruf"
        else -> null
    }

    /** Pesan untuk kategori, jenis karya, atau kota (lihat namaHuruf), atau null jika valid. */
    fun pesanNamaHuruf(teks: String, namaKolom: String, maks: Int): String? = when {
        teks.isEmpty() -> "$namaKolom wajib diisi"
        teks.length > maks -> "$namaKolom maksimal $maks karakter"
        !namaHuruf(teks) -> "$namaKolom hanya boleh huruf, tanpa angka atau simbol, minimal 3 huruf"
        else -> null
    }

    /** Pesan untuk nama universitas atau label banner (lihat namaData), atau null jika valid. */
    fun pesanNamaData(teks: String, namaKolom: String, maks: Int): String? = when {
        teks.isEmpty() -> "$namaKolom wajib diisi"
        teks.length > maks -> "$namaKolom maksimal $maks karakter"
        !namaData(teks) -> "$namaKolom minimal 3 huruf, tanpa simbol seperti @ # $"
        else -> null
    }
}
