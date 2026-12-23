package com.example.risti.modeldata

import kotlinx.serialization.Serializable

/**
 * Respons GET /review/karya (REQ-37).
 * jumlah berisi banyaknya karya per status untuk label tab, misalnya {"Menunggu": 2, ...}.
 * Karya di sini tidak memuat nama, NIM, atau universitas penulis (double blind, BR-13).
 */
@Serializable
data class DaftarReview(
    val jumlah: Map<String, Int> = emptyMap(),
    val karya: List<Karya> = emptyList()
)

/** Body PATCH /review/karya/{id}/status. alasan hanya diisi saat menolak (REQ-40). */
@Serializable
data class UbahStatusRequest(
    val status: String,
    val alasan: String? = null
)

/** Isi data respons setelah status diubah. */
@Serializable
data class HasilReview(
    val id: Int,
    val status: String
)