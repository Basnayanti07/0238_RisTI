package com.example.risti.viewmodel

import com.example.risti.modeldata.UniversitasAdmin
import com.example.risti.modeldata.UniversitasRequest
import com.example.risti.repositori.RepositoriAdmin

/** Isi form tambah dan ubah universitas (REQ-44). */
data class FormUniversitas(
    val kodePt: String = "",
    val nama: String = "",
    val singkatan: String = "",
    val kota: String = ""
)

/** Kode PT dari PDDikti selalu 6 digit (REQ-44, BR-15). */
const val PANJANG_KODE_PT = 6

/** Tab Universitas di Data Master (SRS 3.12, REQ-44..47). */
class UniversitasAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : KelolaDataViewModel<UniversitasAdmin, FormUniversitas>(FormUniversitas()) {

    /** REQ-45, REQ-47 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarUniversitas(q)

    /** REQ-44 */
    override suspend fun kirim(id: Int?, form: FormUniversitas) =
        repositoriAdmin.simpanUniversitas(
            id,
            UniversitasRequest(
                kodePt = form.kodePt.trim(),
                nama = form.nama.trim(),
                singkatan = form.singkatan.trim(),
                kota = form.kota.trim()
            )
        )

    /** REQ-46: server menolak jika masih ada mahasiswa atau reviewer (BR-10). */
    override suspend fun hapusData(item: UniversitasAdmin) = repositoriAdmin.hapusUniversitas(item.id)

    override fun idDari(item: UniversitasAdmin) = item.id

    override fun formDari(item: UniversitasAdmin) =
        FormUniversitas(item.kodePt, item.nama, item.singkatan, item.kota)

    /** REQ-44: semua wajib diisi dan kode PT 6 digit. Duplikat diperiksa server (BR-09). */
    override fun periksa(form: FormUniversitas, tambah: Boolean): String? = when {
        listOf(form.kodePt, form.nama, form.singkatan, form.kota).any { it.isBlank() } ->
            "Kode PT, nama, singkatan, dan kota wajib diisi"
        form.kodePt.trim().length != PANJANG_KODE_PT || !form.kodePt.trim().all { it in '0'..'9' } ->
            "Kode PT harus 6 digit angka sesuai PDDikti"
        else -> null
    }
}