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
                nama = Validasi.rapikan(form.nama),
                singkatan = form.singkatan.trim().uppercase(),
                kota = Validasi.rapikan(form.kota)
            )
        )

    /** REQ-46: server menolak jika masih ada mahasiswa atau reviewer (BR-10). */
    override suspend fun hapusData(item: UniversitasAdmin) = repositoriAdmin.hapusUniversitas(item.id)

    override fun idDari(item: UniversitasAdmin) = item.id

    override fun formDari(item: UniversitasAdmin) =
        FormUniversitas(item.kodePt, item.nama, item.singkatan, item.kota)

    /**
     * REQ-44: semua wajib diisi dan kode PT 6 digit; nama minimal 3 huruf tanpa simbol khusus (boleh angka, contoh
     * Universitas 17 Agustus 1945); kota hanya huruf;
     * singkatan 2-20 huruf/angka tanpa spasi. Kode PT, nama, dan singkatan kembar diperiksa server (BR-09).
     */
    override fun periksa(form: FormUniversitas, tambah: Boolean): ErrorKolom? {
        val kodePt = form.kodePt.trim()
        val singkatan = form.singkatan.trim()
        when {
            kodePt.isEmpty() -> return ErrorKolom(KOLOM_KODE_PT, "Kode PT wajib diisi")
            kodePt.length != PANJANG_KODE_PT || !Validasi.hanyaAngka(kodePt) ->
                return ErrorKolom(KOLOM_KODE_PT, "Kode PT harus 6 digit angka sesuai PDDikti")
        }
        Validasi.pesanNamaData(Validasi.rapikan(form.nama), "Nama universitas", Validasi.MAKS_NAMA_UNIVERSITAS)
            ?.let { return ErrorKolom(KOLOM_NAMA, it) }
        when {
            singkatan.isEmpty() -> return ErrorKolom(KOLOM_SINGKATAN, "Singkatan wajib diisi")
            !Validasi.singkatan(singkatan) ->
                return ErrorKolom(KOLOM_SINGKATAN, "Singkatan 2-20 huruf atau angka tanpa spasi, contoh UMY")
        }
        Validasi.pesanNamaHuruf(Validasi.rapikan(form.kota), "Kota", Validasi.MAKS_KOTA)
            ?.let { return ErrorKolom(KOLOM_KOTA, it) }
        return null
    }

    companion object {
        const val KOLOM_KODE_PT = "kode_pt"
        const val KOLOM_NAMA = "nama"
        const val KOLOM_SINGKATAN = "singkatan"
        const val KOLOM_KOTA = "kota"
    }
}