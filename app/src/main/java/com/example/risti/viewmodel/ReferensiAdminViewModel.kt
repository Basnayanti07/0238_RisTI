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

    /** Panjang maksimal nama sesuai Kamus Data: kategori 50, jenis karya 30. */
    abstract val maksNama: Int

    override fun idDari(item: ReferensiAdmin) = item.id

    override fun formDari(item: ReferensiAdmin) = item.nama

    /** Nama wajib diisi, hanya huruf (tanpa angka atau simbol), minimal 3 huruf; nama kembar diperiksa server (BR-09). */
    override fun periksa(form: String, tambah: Boolean): ErrorKolom? =
        Validasi.pesanNamaHuruf(Validasi.rapikan(form), "Nama $namaData", maksNama)?.let { ErrorKolom(KOLOM_NAMA, it) }

    companion object {
        const val KOLOM_NAMA = "nama"
    }
}

/** Tab Kategori di Data Master (SRS 3.14, REQ-53..56). Kategori juga menjadi keahlian reviewer. */
class KategoriAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : ReferensiAdminViewModel() {

    override val namaData = "kategori"
    override val maksNama = Validasi.MAKS_KATEGORI

    /** REQ-54, REQ-56 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarKategori(q)

    /** REQ-53 */
    override suspend fun kirim(id: Int?, form: String) = repositoriAdmin.simpanKategori(id, Validasi.rapikan(form))

    /** REQ-55: ditolak server jika masih dipakai karya atau menjadi keahlian reviewer (BR-10). */
    override suspend fun hapusData(item: ReferensiAdmin) = repositoriAdmin.hapusKategori(item.id)
}

/** Tab Jenis Karya di Data Master (SRS 3.15, REQ-57..60). */
class JenisKaryaAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : ReferensiAdminViewModel() {

    override val namaData = "jenis karya"
    override val maksNama = Validasi.MAKS_JENIS_KARYA

    /** REQ-58, REQ-60 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarJenisKarya(q)

    /** REQ-57 */
    override suspend fun kirim(id: Int?, form: String) = repositoriAdmin.simpanJenisKarya(id, Validasi.rapikan(form))

    /** REQ-59: ditolak server jika masih dipakai karya (BR-10). */
    override suspend fun hapusData(item: ReferensiAdmin) = repositoriAdmin.hapusJenisKarya(item.id)
}