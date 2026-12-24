package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.Karya
import com.example.risti.repositori.RepositoriKarya
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Karya Saya. */
data class KaryaSayaUiState(
    val kataKunci: String = "",
    val karya: List<Karya> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    /** Karya yang sedang ditanyakan di dialog Hapus data; null jika dialog tertutup. */
    val karyaAkanDihapus: Karya? = null,
    val sedangMenghapus: Boolean = false,
    /** Bottom sheet form unggah atau ubah karya sedang terbuka (SRS 4.1). */
    val formTerbuka: Boolean = false,
    /** id karya yang diubah di bottom sheet; null berarti unggah karya baru. */
    val idKaryaDiubah: Int? = null,
    /** Pesan sekali tampil untuk snackbar. */
    val pesanInfo: String? = null
)

class KaryaSayaViewModel(private val repositoriKarya: RepositoriKarya) : ViewModel() {

    private val _uiState = MutableStateFlow(KaryaSayaUiState())
    val uiState: StateFlow<KaryaSayaUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /** Dipanggil setiap halaman tampil, agar status dan perubahan terbaru langsung terlihat. */
    fun muat() {
        jalankan(jeda = 0L)
    }

    /** REQ-29: cari karya sendiri berdasarkan judul. */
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
                val hasil = repositoriKarya.karyaSaya(_uiState.value.kataKunci.trim().ifBlank { null })
                _uiState.update { it.copy(karya = hasil, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    // ---------------- REQ-23, REQ-27: form unggah dan ubah di bottom sheet ----------------

    fun bukaUnggah() {
        _uiState.update { it.copy(formTerbuka = true, idKaryaDiubah = null) }
    }

    fun bukaUbah(karya: Karya) {
        _uiState.update { it.copy(formTerbuka = true, idKaryaDiubah = karya.id) }
    }

    fun tutupForm() {
        _uiState.update { it.copy(formTerbuka = false, idKaryaDiubah = null) }
    }

    /** Unggah atau ubah berhasil: tutup bottom sheet, tampilkan pesan server, dan muat ulang daftar. */
    fun formTersimpan(pesan: String) {
        _uiState.update { it.copy(formTerbuka = false, idKaryaDiubah = null, pesanInfo = pesan) }
        muat()
    }

    // ---------------- REQ-28: hapus setelah konfirmasi ----------------

    /** REQ-28: buka dialog konfirmasi Hapus data. */
    fun mintaHapus(karya: Karya) {
        _uiState.update { it.copy(karyaAkanDihapus = karya) }
    }

    fun batalHapus() {
        _uiState.update { it.copy(karyaAkanDihapus = null) }
    }

    /** REQ-28: hapus setelah dikonfirmasi, lalu muat ulang daftar. */
    fun hapus() {
        val karya = _uiState.value.karyaAkanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenghapus = true) }
            try {
                val pesan = repositoriKarya.hapusKarya(karya.id)
                _uiState.update {
                    it.copy(sedangMenghapus = false, karyaAkanDihapus = null, pesanInfo = pesan)
                }
                muat()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMenghapus = false, karyaAkanDihapus = null, pesanInfo = pesanError(e))
                }
            }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}