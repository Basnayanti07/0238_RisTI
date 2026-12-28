package com.example.risti.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Ringkasan Dashboard admin (REQ-42).
 * karya berisi jumlah per status: {"Menunggu": 1, "Disetujui": 4, "Ditolak": 0}.
 */
@Serializable
data class Statistik(
    val universitas: Int,
    val reviewer: Int,
    val mahasiswa: Int,
    val karya: Map<String, Int> = emptyMap()
)

/** Universitas di tab Data Master, beserta jumlah mahasiswa dan reviewernya (REQ-45). */
@Serializable
data class UniversitasAdmin(
    val id: Int,
    @SerialName("kode_pt") val kodePt: String,
    val nama: String,
    val singkatan: String,
    val kota: String,
    @SerialName("jumlah_mahasiswa") val jumlahMahasiswa: Int = 0,
    @SerialName("jumlah_reviewer") val jumlahReviewer: Int = 0
)

/** Body POST dan PUT /admin/universitas (REQ-44). */
@Serializable
data class UniversitasRequest(
    @SerialName("kode_pt") val kodePt: String,
    val nama: String,
    val singkatan: String,
    val kota: String
)

/** Reviewer di tab Data Master beserta universitas dan keahliannya (REQ-50). */
@Serializable
data class Reviewer(
    val id: Int,
    val nama: String,
    val nidn: String,
    val email: String,
    @SerialName("universitas_id") val universitasId: Int,
    val universitas: String,
    @SerialName("universitas_singkatan") val universitasSingkatan: String,
    @SerialName("kategori_id") val kategoriId: Int,
    val keahlian: String,
    @SerialName("jumlah_karya") val jumlahKarya: Int = 0
)

/** Body POST dan PUT /admin/reviewer (REQ-48). Password kosong saat mengubah = password lama tetap. */
@Serializable
data class ReviewerRequest(
    val nama: String,
    val nidn: String,
    @SerialName("universitas_id") val universitasId: Int,
    @SerialName("kategori_id") val kategoriId: Int,
    val email: String,
    val password: String
)

/**
 * Kategori atau jenis karya di tab Data Master beserta jumlah karyanya (REQ-54, REQ-58).
 * jumlahReviewer hanya dikirim untuk kategori: banyaknya reviewer yang berkeahlian kategori itu.
 */
@Serializable
data class ReferensiAdmin(
    val id: Int,
    val nama: String,
    @SerialName("jumlah_karya") val jumlahKarya: Int = 0,
    @SerialName("jumlah_reviewer") val jumlahReviewer: Int = 0
)

/** Body POST dan PUT /kategori dan /jenis-karya (REQ-53, REQ-57). */
@Serializable
data class NamaRequest(val nama: String)

/** Body POST dan PUT /karya-pilihan (REQ-61). warna salah satu hex dari DaftarWarnaBanner. */
@Serializable
data class KaryaPilihanRequest(
    @SerialName("karya_id") val karyaId: Int,
    val label: String,
    val warna: String
)

/** Isi data respons tambah dan ubah data admin: { "id": 5 }. */
@Serializable
data class IdData(val id: Int)