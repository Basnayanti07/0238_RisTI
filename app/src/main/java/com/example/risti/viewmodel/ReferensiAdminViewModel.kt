package com.example.risti.viewmodel

import com.example.risti.modeldata.ReferensiAdmin
import com.example.risti.repositori.RepositoriAdmin

/**
 * Kategori dan jenis karya sama-sama hanya berisi nama (REQ-53, REQ-57), jadi form-nya cukup String.
 * Kelas dasar ini dipakai bersama oleh tab Kategori dan tab Jenis Karya.
 */
abstract class ReferensiAdminViewModel : KelolaDataViewModel<ReferensiAdmin, String>("") {

    /** Kata yang dipakai pesan, misalnya "kategori" atau "jenis karya". */
    protected abstract val namaData: String

    override fun idDari(item: ReferensiAdmin) = item.id

    override fun formDari(item: ReferensiAdmin) = item.nama

    /** Nama wajib diisi; nama yang sudah ada diperiksa server (BR-09). */
    override fun periksa(form: String, tambah: Boolean): String? =
        if (form.isBlank()) "Nama $namaData wajib diisi" else null
}

/** Tab Kategori di Data Master (SRS 3.14, REQ-53..56). Kategori juga menjadi keahlian reviewer. */
class KategoriAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : ReferensiAdminViewModel() {

    override val namaData = "kategori"

    /** REQ-54, REQ-56 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarKategori(q)

    /** REQ-53 */
    override suspend fun kirim(id: Int?, form: String) = repositoriAdmin.simpanKategori(id, form.trim())

    /** REQ-55: ditolak server jika masih dipakai karya atau menjadi keahlian reviewer (BR-10). */
    override suspend fun hapusData(item: ReferensiAdmin) = repositoriAdmin.hapusKategori(item.id)
}

/** Tab Jenis Karya di Data Master (SRS 3.15, REQ-57..60). */
class JenisKaryaAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : ReferensiAdminViewModel() {

    override val namaData = "jenis karya"

    /** REQ-58, REQ-60 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarJenisKarya(q)

    /** REQ-57 */
    override suspend fun kirim(id: Int?, form: String) = repositoriAdmin.simpanJenisKarya(id, form.trim())

    /** REQ-59: ditolak server jika masih dipakai karya (BR-10). */
    override suspend fun hapusData(item: ReferensiAdmin) = repositoriAdmin.hapusJenisKarya(item.id)
}