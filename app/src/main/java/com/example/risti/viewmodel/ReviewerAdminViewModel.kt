package com.example.risti.viewmodel

import android.util.Patterns
import androidx.lifecycle.viewModelScope
import com.example.risti.modeldata.Referensi
import com.example.risti.modeldata.Reviewer
import com.example.risti.modeldata.ReviewerRequest
import com.example.risti.modeldata.Universitas
import com.example.risti.repositori.RepositoriAdmin
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Isi form tambah dan ubah reviewer (REQ-48). Saat mengubah, password boleh dikosongkan. */
data class FormReviewer(
    val nama: String = "",
    val nidn: String = "",
    val universitasId: Int? = null,
    val kategoriId: Int? = null,
    val email: String = "",
    val password: String = ""
)

/** NIDN selalu 10 digit angka (REQ-49). */
const val PANJANG_NIDN = 10

/** Tab Reviewer di Data Master (SRS 3.13, REQ-48..52). */
class ReviewerAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : KelolaDataViewModel<Reviewer, FormReviewer>(FormReviewer()) {

    /** Pilihan dropdown universitas dan keahlian (kategori) di form. */
    private val _pilihanUniversitas = MutableStateFlow<List<Universitas>>(emptyList())
    val pilihanUniversitas: StateFlow<List<Universitas>> = _pilihanUniversitas.asStateFlow()

    private val _pilihanKategori = MutableStateFlow<List<Referensi>>(emptyList())
    val pilihanKategori: StateFlow<List<Referensi>> = _pilihanKategori.asStateFlow()

    /** Pilihan dimuat ulang setiap form dibuka, agar universitas dan kategori baru ikut tampil. */
    private fun muatPilihan() {
        viewModelScope.launch {
            runCatching { repositoriAdmin.pilihanUniversitas() }.onSuccess { _pilihanUniversitas.value = it }
            runCatching { repositoriAdmin.pilihanKategori() }.onSuccess { _pilihanKategori.value = it }
        }
    }

    override fun bukaTambah() {
        muatPilihan()
        super.bukaTambah()
    }

    override fun bukaUbah(item: Reviewer) {
        muatPilihan()
        super.bukaUbah(item)
    }

    /** REQ-50, REQ-52 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarReviewer(q)

    /** REQ-48: akun login reviewer dibuat sekaligus; password disimpan server sebagai hash (REQ-49). */
    override suspend fun kirim(id: Int?, form: FormReviewer) =
        repositoriAdmin.simpanReviewer(
            id,
            ReviewerRequest(
                nama = form.nama.trim(),
                nidn = form.nidn.trim(),
                universitasId = form.universitasId ?: 0,
                kategoriId = form.kategoriId ?: 0,
                email = form.email.trim(),
                password = form.password
            )
        )

    /** REQ-51: server menolak jika reviewer masih memiliki karya (BR-10). */
    override suspend fun hapusData(item: Reviewer) = repositoriAdmin.hapusReviewer(item.id)

    override fun idDari(item: Reviewer) = item.id

    /** Password tidak pernah dikirim server, jadi form ubah dimulai dengan password kosong. */
    override fun formDari(item: Reviewer) = FormReviewer(
        nama = item.nama,
        nidn = item.nidn,
        universitasId = item.universitasId,
        kategoriId = item.kategoriId,
        email = item.email
    )

    /** REQ-48, REQ-49. Email dan NIDN yang sudah dipakai diperiksa server (BR-07). */
    override fun periksa(form: FormReviewer, tambah: Boolean): String? {
        val nidn = form.nidn.trim()
        return when {
            form.nama.isBlank() || nidn.isEmpty() || form.universitasId == null ||
                    form.kategoriId == null || form.email.isBlank() || (tambah && form.password.isEmpty()) ->
                if (tambah) "Nama, NIDN, universitas, keahlian, email, dan password wajib diisi"
                else "Nama, NIDN, universitas, keahlian, dan email wajib diisi"
            nidn.length != PANJANG_NIDN || !nidn.all { it in '0'..'9' } -> "NIDN harus 10 digit angka"
            !Patterns.EMAIL_ADDRESS.matcher(form.email.trim()).matches() -> "Format email tidak valid"
            form.password.isNotEmpty() && form.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
    }
}