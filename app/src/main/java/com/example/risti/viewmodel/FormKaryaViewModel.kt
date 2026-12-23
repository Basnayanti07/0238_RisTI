package com.example.risti.viewmodel

import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.FormKarya
import com.example.risti.modeldata.Referensi
import com.example.risti.repositori.RepositoriKarya
import com.example.risti.view.route.DestinasiFormKarya
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

/** Batas ukuran PDF: 10 MB (REQ-23, SRS 5.1). */
private const val UKURAN_MAKS_PDF = 10L * 1024 * 1024

/** Seluruh state form unggah dan ubah karya. */
data class FormKaryaUiState(
    val modeUbah: Boolean = false,
    val judul: String = "",
    val abstrak: String = "",
    val tahun: String = "",
    val kategori: Referensi? = null,
    val jenis: Referensi? = null,
    val daftarKategori: List<Referensi> = emptyList(),
    val daftarJenis: List<Referensi> = emptyList(),
    /** File PDF yang dipilih; null berarti belum dipilih (atau tetap memakai file lama saat ubah). */
    val berkas: Uri? = null,
    val namaBerkas: String? = null,
    val errorJudul: String? = null,
    val errorAbstrak: String? = null,
    val errorTahun: String? = null,
    val errorKategori: String? = null,
    val errorJenis: String? = null,
    val errorBerkas: String? = null,
    val sedangMemuat: Boolean = true,
    val sedangMenyimpan: Boolean = false,
    /** Pesan error dari server untuk snackbar. */
    val pesanError: String? = null,
    /** Diisi pesan berhasil dari server; halaman lalu kembali ke Karya Saya. */
    val pesanBerhasil: String? = null
)

class FormKaryaViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriKarya: RepositoriKarya
) : ViewModel() {

    private val idKarya: Int =
        savedStateHandle.get<Int>(DestinasiFormKarya.idKaryaArg) ?: DestinasiFormKarya.TANPA_ID

    private val _uiState = MutableStateFlow(FormKaryaUiState(modeUbah = idKarya > 0))
    val uiState: StateFlow<FormKaryaUiState> = _uiState.asStateFlow()

    init {
        muatAwal()
    }

    /** Memuat pilihan kategori dan jenis; pada mode ubah sekaligus mengisi form dengan data lama. */
    fun muatAwal() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val kategori = repositoriKarya.daftarKategori()
                val jenis = repositoriKarya.daftarJenisKarya()
                _uiState.update { it.copy(daftarKategori = kategori, daftarJenis = jenis) }

                if (idKarya > 0) {
                    val karya = repositoriKarya.detailKarya(idKarya)
                    _uiState.update {
                        it.copy(
                            judul = karya.judul,
                            abstrak = karya.abstrak,
                            tahun = karya.tahun.toString(),
                            kategori = kategori.firstOrNull { k -> k.id == karya.kategoriId },
                            jenis = jenis.firstOrNull { j -> j.id == karya.jenisId }
                        )
                    }
                }
                _uiState.update { it.copy(sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v, errorJudul = null) }
    fun ubahAbstrak(v: String) = _uiState.update { it.copy(abstrak = v, errorAbstrak = null) }

    /** Tahun hanya menerima angka, maksimal 4 digit. */
    fun ubahTahun(v: String) {
        if (v.length <= 4 && v.all { it.isDigit() }) {
            _uiState.update { it.copy(tahun = v, errorTahun = null) }
        }
    }

    fun pilihKategori(k: Referensi) = _uiState.update { it.copy(kategori = k, errorKategori = null) }
    fun pilihJenis(j: Referensi) = _uiState.update { it.copy(jenis = j, errorJenis = null) }

    /**
     * REQ-23: pemilih file sudah dibatasi ke PDF; di sini ukurannya diperiksa.
     * nama dan ukuran dibaca halaman dari ContentResolver, karena ViewModel tidak memegang Context.
     */
    fun pilihBerkas(uri: Uri, nama: String, ukuran: Long) {
        if (ukuran > UKURAN_MAKS_PDF) {
            _uiState.update {
                it.copy(berkas = null, namaBerkas = null, errorBerkas = "Ukuran file maksimal 10 MB")
            }
        } else {
            _uiState.update { it.copy(berkas = uri, namaBerkas = nama, errorBerkas = null) }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanError = null) }
    }

    /** REQ-23: semua field wajib; file PDF wajib saat unggah dan opsional saat ubah (REQ-27). */
    fun simpan() {
        val s = _uiState.value
        val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
        val tahun = s.tahun.toIntOrNull()

        val errorJudul = if (s.judul.isBlank()) "Judul wajib diisi" else null
        val errorAbstrak = if (s.abstrak.isBlank()) "Abstrak wajib diisi" else null
        val errorTahun = when {
            s.tahun.isBlank() -> "Tahun wajib diisi"
            tahun == null || s.tahun.length != 4 || tahun > tahunSekarang -> "Tahun tidak valid"
            else -> null
        }
        val errorKategori = if (s.kategori == null) "Pilih kategori" else null
        val errorJenis = if (s.jenis == null) "Pilih jenis karya" else null
        val errorBerkas = if (!s.modeUbah && s.berkas == null) "File PDF wajib dipilih" else s.errorBerkas

        if (listOf(errorJudul, errorAbstrak, errorTahun, errorKategori, errorJenis, errorBerkas).any { it != null }) {
            _uiState.update {
                it.copy(
                    errorJudul = errorJudul,
                    errorAbstrak = errorAbstrak,
                    errorTahun = errorTahun,
                    errorKategori = errorKategori,
                    errorJenis = errorJenis,
                    errorBerkas = errorBerkas
                )
            }
            return
        }

        val form = FormKarya(
            judul = s.judul.trim(),
            abstrak = s.abstrak.trim(),
            tahun = tahun!!,
            kategoriId = s.kategori!!.id,
            jenisId = s.jenis!!.id
        )

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                val pesan = if (s.modeUbah) {
                    repositoriKarya.ubahKarya(idKarya, form, s.berkas)
                } else {
                    repositoriKarya.unggahKarya(form, s.berkas!!)
                }
                _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = pesan) }
            } catch (e: Exception) {
                // Contoh: "Belum ada reviewer di universitas" (REQ-25) atau "File harus berformat PDF".
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = pesanError(e)) }
            }
        }
    }
}