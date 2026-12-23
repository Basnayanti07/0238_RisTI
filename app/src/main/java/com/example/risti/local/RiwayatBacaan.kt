package com.example.risti.local

import android.content.Context
import com.example.risti.modeldata.Karya
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/** Satu karya yang pernah dibuka mahasiswa (REQ-18). Ditampilkan di Profil. */
@Serializable
data class EntriRiwayat(
    val idKarya: Int,
    val judul: String,
    val penulis: String,
    val universitas: String,
    val tahun: Int,
    /** Waktu dibuka dalam milidetik (System.currentTimeMillis). */
    val dibukaPada: Long
)

/**
 * Riwayat bacaan disimpan sebagai file riwayat.json di penyimpanan internal aplikasi,
 * satu folder per akun (REQ-35): data/data/com.example.risti/files/akun_<idPengguna>/riwayat.json
 * Dengan begitu riwayat mahasiswa lain di perangkat yang sama tidak tercampur.
 */
class RiwayatBacaan(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(EntriRiwayat.serializer())

    /** Mencegah dua penulisan file bersamaan. */
    private val kunci = Mutex()

    private fun file(idPengguna: Int): File {
        val folder = File(context.filesDir, "akun_$idPengguna")
        if (!folder.exists()) folder.mkdirs()
        return File(folder, "riwayat.json")
    }

    /** Riwayat terbaru di atas; kosong jika file belum ada atau rusak. */
    suspend fun daftar(idPengguna: Int): List<EntriRiwayat> = withContext(Dispatchers.IO) {
        kunci.withLock { baca(idPengguna) }
    }

    /**
     * REQ-18: mencatat karya yang dibuka. Karya yang sama dipindah ke paling atas,
     * dan hanya 50 entri terakhir yang disimpan.
     */
    suspend fun catat(idPengguna: Int, karya: Karya) = withContext(Dispatchers.IO) {
        kunci.withLock {
            val entri = EntriRiwayat(
                idKarya = karya.id,
                judul = karya.judul,
                penulis = karya.penulis.orEmpty(),
                universitas = karya.universitasSingkatan ?: karya.universitas.orEmpty(),
                tahun = karya.tahun,
                dibukaPada = System.currentTimeMillis()
            )
            val baru = (listOf(entri) + baca(idPengguna).filterNot { it.idKarya == karya.id }).take(50)
            file(idPengguna).writeText(json.encodeToString(serializer, baru))
        }
    }

    /** REQ-36: Bersihkan riwayat mengosongkan isi file riwayat.json. */
    suspend fun bersihkan(idPengguna: Int) = withContext(Dispatchers.IO) {
        kunci.withLock {
            file(idPengguna).writeText(json.encodeToString(serializer, emptyList()))
        }
    }

    private fun baca(idPengguna: Int): List<EntriRiwayat> {
        val f = file(idPengguna)
        if (!f.exists()) return emptyList()
        return runCatching { json.decodeFromString(serializer, f.readText()) }.getOrDefault(emptyList())
    }
}