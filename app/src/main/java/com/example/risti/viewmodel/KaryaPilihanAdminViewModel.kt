package com.example.risti.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.KaryaPilihanRequest
import com.example.risti.repositori.RepositoriAdmin
import com.example.risti.ui.theme.DaftarWarnaBanner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Isi form tambah dan ubah karya pilihan (REQ-61). warna berupa hex dari DaftarWarnaBanner. */
data class FormKaryaPilihan(
    val karyaId: Int? = null,
    val label: String = "",
    val warna: String = DaftarWarnaBanner.first().hex
)

/** Menu Pilihan admin (SRS 3.16, REQ-61..64). */
class KaryaPilihanAdminViewModel(
    private val repositoriAdmin: RepositoriAdmin
) : KelolaDataViewModel<KaryaPilihan, FormKaryaPilihan>(FormKaryaPilihan()) {

    /** Semua karya Disetujui (REQ-62); disaring lagi di pilihanKarya(). */
    private val _karyaDisetujui = MutableStateFlow<List<Karya>>(emptyList())
    val karyaDisetujui: StateFlow<List<Karya>> = _karyaDisetujui.asStateFlow()

    /** Dimuat ulang setiap form dibuka, agar karya yang baru disetujui ikut tampil. */
    private fun muatKarya() {
        viewModelScope.launch {
            runCatching { repositoriAdmin.karyaDisetujui() }.onSuccess { _karyaDisetujui.value = it }
        }
    }

    override fun bukaTambah() {
        muatKarya()
        super.bukaTambah()
    }

    override fun bukaUbah(item: KaryaPilihan) {
        muatKarya()
        super.bukaUbah(item)
    }

    /**
     * REQ-62: pilihan dropdown hanya karya Disetujui yang belum menjadi karya pilihan.
     * Saat mengubah, karya milik banner itu sendiri tetap ditampilkan.
     */
    fun pilihanKarya(karyaDisetujui: List<Karya>, karyaSaatIni: Int?): List<Karya> {
        val sudahDipilih = uiState.value.daftar.map { it.karyaId }.toSet() - setOfNotNull(karyaSaatIni)
        return karyaDisetujui.filter { it.id !in sudahDipilih }
    }

    /** REQ-64 */
    override suspend fun ambilDaftar(q: String?) = repositoriAdmin.daftarKaryaPilihan(q)

    /** REQ-61, REQ-62, BR-08 */
    override suspend fun kirim(id: Int?, form: FormKaryaPilihan) =
        repositoriAdmin.simpanKaryaPilihan(
            id,
            KaryaPilihanRequest(karyaId = form.karyaId ?: 0, label = Validasi.rapikan(form.label), warna = form.warna)
        )

    /** REQ-63 */
    override suspend fun hapusData(item: KaryaPilihan) = repositoriAdmin.hapusKaryaPilihan(item.id)

    override fun idDari(item: KaryaPilihan) = item.id

    /** Warna lama di luar lima warna tetap diganti Hijau UMY agar pilihan warna tetap valid. */
    override fun formDari(item: KaryaPilihan) = FormKaryaPilihan(
        karyaId = item.karyaId,
        label = item.label,
        warna = DaftarWarnaBanner.firstOrNull { it.hex.equals(item.warna, ignoreCase = true) }?.hex
            ?: DaftarWarnaBanner.first().hex
    )

    /** REQ-61: karya wajib dipilih; label minimal 3 huruf tanpa simbol khusus, maksimal 50 karakter. */
    override fun periksa(form: FormKaryaPilihan, tambah: Boolean): ErrorKolom? = when {
        form.karyaId == null -> ErrorKolom(KOLOM_KARYA, "Karya wajib dipilih")
        else -> Validasi.pesanNamaData(Validasi.rapikan(form.label), "Label", Validasi.MAKS_LABEL)
            ?.let { ErrorKolom(KOLOM_LABEL, it) }
    }

    companion object {
        const val KOLOM_KARYA = "karya"
        const val KOLOM_LABEL = "label"
    }
}