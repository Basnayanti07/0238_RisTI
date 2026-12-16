package com.example.risti.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Universitas hasil impor PDDikti (BR-15), untuk dropdown registrasi (REQ-01) dan filter Beranda (REQ-13). */
@Serializable
data class Universitas(
    val id: Int,
    @SerialName("kode_pt") val kodePt: String,
    val nama: String,
    val singkatan: String? = null,
    val kota: String? = null
)