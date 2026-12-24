package com.example.risti.repositori

import android.content.Context
import com.example.risti.apiservice.ApiService
import com.example.risti.modeldata.DaftarReview
import com.example.risti.modeldata.UbahStatusRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Sumber data halaman Review (SRS 3.10). */
interface RepositoriReview {
    suspend fun daftar(status: String? = null, q: String? = null): DaftarReview

    /** Mengembalikan pesan berhasil dari server. */
    suspend fun setujui(id: Int): String
    suspend fun tolak(id: Int, alasan: String): String

    /** Mengunduh PDF ke cache aplikasi untuk dibaca di dalam aplikasi (REQ-38). */
    suspend fun unduhPdfSementara(id: Int): File
}

class JaringanRepositoriReview(
    private val apiService: ApiService,
    private val context: Context
) : RepositoriReview {

    /** REQ-37: hanya karya yang ditugaskan kepada reviewer ini, tanpa identitas penulis. */
    override suspend fun daftar(status: String?, q: String?): DaftarReview =
        apiService.karyaReview(status, q).data ?: DaftarReview()

    /** REQ-39 */
    override suspend fun setujui(id: Int): String =
        apiService.ubahStatusReview(id, UbahStatusRequest(status = "Disetujui")).message

    /** REQ-40: server juga memeriksa alasan minimal 10 karakter. */
    override suspend fun tolak(id: Int, alasan: String): String =
        apiService.ubahStatusReview(id, UbahStatusRequest(status = "Ditolak", alasan = alasan)).message

    /**
     * Berbeda dengan Unduh PDF di Detail (filesDir/unduhan), file di sini disimpan di cache
     * aplikasi: hanya untuk dibaca reviewer, tidak terlihat di aplikasi Files, dan boleh
     * dihapus Android kapan saja.
     */
    override suspend fun unduhPdfSementara(id: Int): File {
        val body = apiService.unduhBerkas(id)
        return withContext(Dispatchers.IO) {
            val file = File(context.cacheDir, "review_$id.pdf")
            body.use { isi -> file.outputStream().use { keluar -> isi.byteStream().copyTo(keluar) } }
            file
        }
    }
}