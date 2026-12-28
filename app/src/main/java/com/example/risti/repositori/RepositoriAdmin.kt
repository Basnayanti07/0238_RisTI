package com.example.risti.repositori

import com.example.risti.apiservice.ApiService
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.KaryaPilihanRequest
import com.example.risti.modeldata.NamaRequest
import com.example.risti.modeldata.Referensi
import com.example.risti.modeldata.ReferensiAdmin
import com.example.risti.modeldata.Reviewer
import com.example.risti.modeldata.ReviewerRequest
import com.example.risti.modeldata.Statistik
import com.example.risti.modeldata.Universitas
import com.example.risti.modeldata.UniversitasAdmin
import com.example.risti.modeldata.UniversitasRequest

/**
 * Sumber data fitur admin: Dashboard (SRS 3.11), Data Master (SRS 3.12-3.15),
 * dan Karya Pilihan (SRS 3.16).
 *
 * Fungsi simpan menerima id null untuk menambah dan id berisi untuk mengubah.
 * Fungsi simpan dan hapus mengembalikan pesan berhasil dari server; pesan gagal
 * dilempar sebagai exception dan diubah menjadi teks oleh pesanError().
 */
interface RepositoriAdmin {
    suspend fun statistik(): Statistik

    suspend fun daftarUniversitas(q: String? = null): List<UniversitasAdmin>
    suspend fun simpanUniversitas(id: Int?, data: UniversitasRequest): String
    suspend fun hapusUniversitas(id: Int): String

    suspend fun daftarReviewer(q: String? = null): List<Reviewer>
    suspend fun simpanReviewer(id: Int?, data: ReviewerRequest): String
    suspend fun hapusReviewer(id: Int): String

    suspend fun daftarKategori(q: String? = null): List<ReferensiAdmin>
    suspend fun simpanKategori(id: Int?, nama: String): String
    suspend fun hapusKategori(id: Int): String

    suspend fun daftarJenisKarya(q: String? = null): List<ReferensiAdmin>
    suspend fun simpanJenisKarya(id: Int?, nama: String): String
    suspend fun hapusJenisKarya(id: Int): String

    suspend fun daftarKaryaPilihan(q: String? = null): List<KaryaPilihan>
    suspend fun simpanKaryaPilihan(id: Int?, data: KaryaPilihanRequest): String
    suspend fun hapusKaryaPilihan(id: Int): String

    /** Pilihan dropdown form reviewer: universitas dan keahlian (REQ-48). */
    suspend fun pilihanUniversitas(): List<Universitas>
    suspend fun pilihanKategori(): List<Referensi>

    /** Pilihan dropdown form karya pilihan: hanya karya Disetujui (REQ-62). */
    suspend fun karyaDisetujui(): List<Karya>
}

class JaringanRepositoriAdmin(private val apiService: ApiService) : RepositoriAdmin {

    /** REQ-42, REQ-43 */
    override suspend fun statistik(): Statistik =
        apiService.statistik().data ?: throw IllegalStateException("Ringkasan tidak tersedia")

    // ---------------- Universitas (REQ-44..47) ----------------

    override suspend fun daftarUniversitas(q: String?): List<UniversitasAdmin> =
        apiService.universitasAdmin(q).data ?: emptyList()

    override suspend fun simpanUniversitas(id: Int?, data: UniversitasRequest): String =
        if (id == null) apiService.tambahUniversitas(data).message
        else apiService.ubahUniversitas(id, data).message

    override suspend fun hapusUniversitas(id: Int): String =
        apiService.hapusUniversitas(id).message

    // ---------------- Reviewer (REQ-48..52) ----------------

    override suspend fun daftarReviewer(q: String?): List<Reviewer> =
        apiService.reviewerAdmin(q).data ?: emptyList()

    override suspend fun simpanReviewer(id: Int?, data: ReviewerRequest): String =
        if (id == null) apiService.tambahReviewer(data).message
        else apiService.ubahReviewer(id, data).message

    override suspend fun hapusReviewer(id: Int): String =
        apiService.hapusReviewer(id).message

    // ---------------- Kategori (REQ-53..56) ----------------

    override suspend fun daftarKategori(q: String?): List<ReferensiAdmin> =
        apiService.kategoriAdmin(q).data ?: emptyList()

    override suspend fun simpanKategori(id: Int?, nama: String): String =
        if (id == null) apiService.tambahKategori(NamaRequest(nama)).message
        else apiService.ubahKategori(id, NamaRequest(nama)).message

    override suspend fun hapusKategori(id: Int): String =
        apiService.hapusKategori(id).message

    // ---------------- Jenis karya (REQ-57..60) ----------------

    override suspend fun daftarJenisKarya(q: String?): List<ReferensiAdmin> =
        apiService.jenisKaryaAdmin(q).data ?: emptyList()

    override suspend fun simpanJenisKarya(id: Int?, nama: String): String =
        if (id == null) apiService.tambahJenisKarya(NamaRequest(nama)).message
        else apiService.ubahJenisKarya(id, NamaRequest(nama)).message

    override suspend fun hapusJenisKarya(id: Int): String =
        apiService.hapusJenisKarya(id).message

    // ---------------- Karya pilihan (REQ-61..64) ----------------

    override suspend fun daftarKaryaPilihan(q: String?): List<KaryaPilihan> =
        apiService.karyaPilihanAdmin(q).data ?: emptyList()

    override suspend fun simpanKaryaPilihan(id: Int?, data: KaryaPilihanRequest): String =
        if (id == null) apiService.tambahKaryaPilihan(data).message
        else apiService.ubahKaryaPilihan(id, data).message

    override suspend fun hapusKaryaPilihan(id: Int): String =
        apiService.hapusKaryaPilihan(id).message

    // ---------------- Pilihan dropdown ----------------

    override suspend fun pilihanUniversitas(): List<Universitas> =
        apiService.daftarUniversitas().data ?: emptyList()

    override suspend fun pilihanKategori(): List<Referensi> =
        apiService.daftarKategori().data ?: emptyList()

    /** GET /karya hanya mengembalikan karya Disetujui (BR-03). */
    override suspend fun karyaDisetujui(): List<Karya> =
        apiService.daftarKarya().data ?: emptyList()
}