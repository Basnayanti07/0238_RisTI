package com.example.risti.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Satu karya dari RisTI API. Dipakai Beranda, Detail, dan Karya Saya.
 * Server tidak pernah mengirim data reviewer (double blind, BR-13).
 * penulis dan universitas hanya ada di daftar/detail Beranda; alasanPenolakan hanya di Karya Saya.
 */
@Serializable
data class Karya(
    val id: Int,
    val judul: String,
    val abstrak: String = "",
    val tahun: Int,
    val status: String,
    @SerialName("alasan_penolakan") val alasanPenolakan: String? = null,
    @SerialName("kategori_id") val kategoriId: Int,
    val kategori: String,
    @SerialName("jenis_id") val jenisId: Int,
    val jenis: String,
    val penulis: String? = null,
    val universitas: String? = null,
    @SerialName("universitas_singkatan") val universitasSingkatan: String? = null,
    @SerialName("created_at") val createdAt: String? = null,
    /** Hanya untuk mahasiswa di Detail: id koleksi jika karya sudah disimpan, null jika belum (REQ-30). */
    @SerialName("koleksi_id") val koleksiId: Int? = null
)

/** Banner karya pilihan di Beranda (REQ-12). warna berupa hex, misalnya "#0B6B3A". */
@Serializable
data class KaryaPilihan(
    val id: Int,
    @SerialName("karya_id") val karyaId: Int,
    val label: String,
    val warna: String,
    val judul: String,
    val tahun: Int,
    val status: String,
    val penulis: String,
    val universitas: String
)

/** Data referensi berbentuk id dan nama: kategori dan jenis karya. */
@Serializable
data class Referensi(
    val id: Int,
    val nama: String
)

/** Data id dari respons unggah dan ubah karya: { "id": 5 }. */
@Serializable
data class IdKarya(val id: Int)

/** Isi form unggah dan ubah karya (REQ-23, REQ-27); file PDF dikirim terpisah. */
data class FormKarya(
    val judul: String,
    val abstrak: String,
    val tahun: Int,
    val kategoriId: Int,
    val jenisId: Int
)