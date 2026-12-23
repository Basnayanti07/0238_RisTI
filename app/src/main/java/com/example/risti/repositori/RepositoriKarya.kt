package com.example.risti.repositori

import com.example.risti.apiservice.ApiService
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.Referensi

/** Sumber data karya. Fungsi untuk Detail dan Karya Saya ditambahkan pada langkah berikutnya. */
interface RepositoriKarya {
    suspend fun daftarKarya(
        q: String? = null,
        universitasId: Int? = null,
        jenisId: Int? = null,
        kategoriId: Int? = null
    ): List<Karya>

    suspend fun karyaPilihan(): List<KaryaPilihan>
    suspend fun daftarKategori(): List<Referensi>
    suspend fun daftarJenisKarya(): List<Referensi>
}

class JaringanRepositoriKarya(
    private val apiService: ApiService
) : RepositoriKarya {

    /** REQ-13, REQ-15: server hanya mengembalikan karya Disetujui yang cocok dengan pencarian. */
    override suspend fun daftarKarya(
        q: String?,
        universitasId: Int?,
        jenisId: Int?,
        kategoriId: Int?
    ): List<Karya> =
        apiService.daftarKarya(q, universitasId, jenisId, kategoriId).data ?: emptyList()

    /** REQ-12: banner Beranda; server sudah menyaring yang belum Disetujui. */
    override suspend fun karyaPilihan(): List<KaryaPilihan> =
        apiService.karyaPilihan().data ?: emptyList()

    override suspend fun daftarKategori(): List<Referensi> =
        apiService.daftarKategori().data ?: emptyList()

    override suspend fun daftarJenisKarya(): List<Referensi> =
        apiService.daftarJenisKarya().data ?: emptyList()
}