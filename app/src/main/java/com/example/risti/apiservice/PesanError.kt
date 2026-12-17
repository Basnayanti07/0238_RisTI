package com.example.risti.apiservice

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

/** Hanya kolom message yang dibutuhkan dari respons error server. */
@Serializable
private data class PesanServer(val message: String = "")

private val jsonPesan = Json { ignoreUnknownKeys = true }

/**
 * Mengubah exception dari Retrofit menjadi pesan untuk ditampilkan di snackbar.
 * Pesan error dibuat oleh server dan ditampilkan apa adanya.
 */
fun pesanError(e: Throwable): String = when (e) {
    is HttpException -> {
        val isi = e.response()?.errorBody()?.string()
        val pesan = isi?.let {
            runCatching { jsonPesan.decodeFromString(PesanServer.serializer(), it).message }.getOrNull()
        }
        if (pesan.isNullOrBlank()) "Terjadi kesalahan di server (${e.code()})" else pesan
    }
    is IOException -> "Tidak dapat terhubung ke server. Pastikan XAMPP menyala."
    else -> e.message ?: "Terjadi kesalahan"
}