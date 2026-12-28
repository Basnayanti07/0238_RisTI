package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.Karya
import com.example.risti.repositori.RepositoriReview
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Tiga kelompok status di halaman Review (REQ-37). */
val DAFTAR_STATUS_REVIEW = listOf("Menunggu", "Disetujui", "Ditolak")

/** Alasan penolakan minimal 10 karakter (REQ-40). */
const val MIN_ALASAN_TOLAK = 10

/** Seluruh state halaman Review. */
data class ReviewUiState(
    val statusDipilih: String = "Menunggu",
    val kataKunci: String = "",
    /** Jumlah karya per status untuk label tab, misalnya "Menunggu (2)". */
    val jumlah: Map<String, Int> = emptyMap(),
    val karya: List<Karya> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    /** Karya yang sedang ditolak; bottom sheet Alasan penolakan terbuka jika tidak null. */
    val karyaDitolak: Karya? = null,
    val alasan: String = "",
    val errorAlasan: String? = null,
    /** Id karya yang sedang dikirim ke server, untuk menonaktifkan tombolnya. */
    val sedangMengirim: Int? = null,
    val pesanInfo: String? = null
)

class ReviewViewModel(private val repositoriReview: RepositoriReview) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /** Dipanggil setiap halaman tampil, agar karya baru dari mahasiswa langsung terlihat. */
    fun muat() = jalankan(jeda = 0L)

    fun pilihStatus(status: String) {
        _uiState.update { it.copy(statusDipilih = status) }
        jalankan(jeda = 0L)
    }

    /** REQ-37: cari berdasarkan judul. */
    fun ubahKataKunci(kataKunci: String) {
        _uiState.update { it.copy(kataKunci = kataKunci) }
        jalankan(jeda = 400L)
    }

    private fun jalankan(jeda: Long) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val s = _uiState.value
                val hasil = repositoriReview.daftar(
                    status = s.statusDipilih,
                    q = s.kataKunci.trim().ifBlank { null }
                )
                _uiState.update { it.copy(jumlah = hasil.jumlah, karya = hasil.karya, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    /** REQ-39: setujui, lalu muat ulang agar karya pindah ke tab Disetujui. */
    fun setujui(karya: Karya) {
        if (_uiState.value.sedangMengirim != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = karya.id) }
            try {
                val pesan = repositoriReview.setujui(karya.id)
                _uiState.update { it.copy(sedangMengirim = null, pesanInfo = pesan) }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = null, pesanInfo = pesanError(e)) }
            }
        }
    }

    /** REQ-40: tombol Tolak langsung membuka bottom sheet Alasan penolakan. */
    fun mulaiTolak(karya: Karya) {
        _uiState.update { it.copy(karyaDitolak = karya, alasan = "", errorAlasan = null) }
    }

    fun ubahAlasan(alasan: String) {
        _uiState.update { it.copy(alasan = alasan, errorAlasan = null) }
    }

    fun batalTolak() {
        _uiState.update { it.copy(karyaDitolak = null, alasan = "", errorAlasan = null) }
    }

    fun kirimTolak() {
        val s = _uiState.value
        val karya = s.karyaDitolak ?: return
        val alasan = s.alasan.trim()
        if (alasan.length < MIN_ALASAN_TOLAK) {
            _uiState.update { it.copy(errorAlasan = "Alasan minimal $MIN_ALASAN_TOLAK karakter") }
            return
        }
        // Alasan menjadi catatan perbaikan bagi penulis, jadi tidak boleh hanya simbol atau angka.
        if (Validasi.jumlahHuruf(alasan) < Validasi.MIN_HURUF_ALASAN) {
            _uiState.update { it.copy(errorAlasan = "Alasan minimal berisi ${Validasi.MIN_HURUF_ALASAN} huruf") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = karya.id) }
            try {
                val pesan = repositoriReview.tolak(karya.id, alasan)
                _uiState.update {
                    it.copy(sedangMengirim = null, karyaDitolak = null, alasan = "", pesanInfo = pesan)
                }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = null, errorAlasan = pesanError(e)) }
            }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}