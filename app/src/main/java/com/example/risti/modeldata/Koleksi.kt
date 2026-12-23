package com.example.risti.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Satu item koleksi mahasiswa (REQ-31): data karya beserta catatan pribadi. */
@Serializable
data class Koleksi(
    val id: Int,
    @SerialName("karya_id") val karyaId: Int,
    val catatan: String = "",
    val judul: String,
    val tahun: Int,
    val status: String,
    val jenis: String,
    val kategori: String,
    val penulis: String,
    val universitas: String,
    @SerialName("created_at") val createdAt: String? = null
)

/** Body POST /koleksi (REQ-30). */
@Serializable
data class SimpanKoleksiRequest(
    @SerialName("karya_id") val karyaId: Int
)

/** Body PUT /koleksi/{id} (REQ-32). */
@Serializable
data class UbahCatatanRequest(
    val catatan: String
)

/** Isi data respons simpan dan ubah koleksi: { "id": 3, ... }. */
@Serializable
data class IdKoleksi(val id: Int)