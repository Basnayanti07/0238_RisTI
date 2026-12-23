package com.example.risti.repositori

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.risti.apiservice.ApiService
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.Referensi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.io.File
import java.io.IOException

/** Sumber data karya. Fungsi untuk Karya Saya ditambahkan pada langkah berikutnya. */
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

    suspend fun detailKarya(id: Int): Karya

    /** Mengunduh PDF ke penyimpanan perangkat; mengembalikan lokasi untuk ditampilkan. */
    suspend fun unduhPdf(id: Int, judul: String): String
}

class JaringanRepositoriKarya(
    private val apiService: ApiService,
    private val context: Context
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

    /** REQ-17: detail karya tanpa identitas reviewer. */
    override suspend fun detailKarya(id: Int): Karya {
        val hasil = apiService.detailKarya(id)
        return hasil.data ?: throw IllegalStateException(hasil.message)
    }

    /**
     * REQ-19: menyimpan PDF ke folder Download/RisTI di perangkat.
     * Nama file dari judul (bukan nama penulis), sama seperti nama dari server.
     */
    override suspend fun unduhPdf(id: Int, judul: String): String {
        val body = apiService.unduhBerkas(id)
        val nama = judul.replace(Regex("[^A-Za-z0-9]+"), "-").trim('-').take(80)
            .ifBlank { "karya-$id" } + ".pdf"
        // Menulis file termasuk pekerjaan berat, jadi dijalankan di thread IO.
        return withContext(Dispatchers.IO) { body.use { simpanPdf(it, nama) } }
    }

    private fun simpanPdf(body: ResponseBody, nama: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            // Android 10 ke atas: folder Download umum lewat MediaStore, tanpa izin tambahan.
            val resolver = context.contentResolver
            val data = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, nama)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/RisTI")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, data)
                ?: throw IOException("File PDF gagal dibuat")
            resolver.openOutputStream(uri)?.use { keluar -> body.byteStream().copyTo(keluar) }
                ?: throw IOException("File PDF gagal ditulis")
            // Tandai selesai agar file terlihat di aplikasi Files.
            data.clear()
            data.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, data, null, null)
            return "Download/RisTI/$nama"
        }

        // Android 7 sampai 9: folder Download milik aplikasi, juga tanpa izin tambahan.
        val folder = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: throw IOException("Penyimpanan tidak tersedia")
        val file = File(folder, nama)
        file.outputStream().use { keluar -> body.byteStream().copyTo(keluar) }
        return file.absolutePath
    }
}
