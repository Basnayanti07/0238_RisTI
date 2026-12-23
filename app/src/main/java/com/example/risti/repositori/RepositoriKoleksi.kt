package com.example.risti.repositori

import com.example.risti.apiservice.ApiService
import com.example.risti.modeldata.Koleksi
import com.example.risti.modeldata.SimpanKoleksiRequest
import com.example.risti.modeldata.UbahCatatanRequest

/** Sumber data koleksi mahasiswa (SRS 3.8). */
interface RepositoriKoleksi {
    suspend fun daftar(q: String? = null): List<Koleksi>

    /** Mengembalikan id koleksi baru (REQ-30). */
    suspend fun simpan(idKarya: Int): Int

    /** Mengembalikan pesan berhasil dari server. */
    suspend fun ubahCatatan(id: Int, catatan: String): String
    suspend fun hapus(id: Int): String
}

class JaringanRepositoriKoleksi(private val apiService: ApiService) : RepositoriKoleksi {

    /** REQ-31, REQ-33 */
    override suspend fun daftar(q: String?): List<Koleksi> =
        apiService.daftarKoleksi(q).data ?: emptyList()

    /** REQ-30: disimpan dengan catatan kosong. */
    override suspend fun simpan(idKarya: Int): Int {
        val hasil = apiService.simpanKoleksi(SimpanKoleksiRequest(idKarya))
        return hasil.data?.id ?: throw IllegalStateException(hasil.message)
    }

    /** REQ-32 */
    override suspend fun ubahCatatan(id: Int, catatan: String): String =
        apiService.ubahCatatanKoleksi(id, UbahCatatanRequest(catatan)).message

    /** REQ-30, REQ-32 */
    override suspend fun hapus(id: Int): String =
        apiService.hapusKoleksi(id).message
}