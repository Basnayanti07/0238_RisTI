package com.example.risti.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.local.RiwayatBacaan
import com.example.risti.modeldata.Karya
import com.example.risti.repositori.RepositoriAuth
import com.example.risti.repositori.RepositoriKarya
import com.example.risti.view.route.DestinasiDetail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Detail karya. */
data class DetailUiState(
    val karya: Karya? = null,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    val sedangMengunduh: Boolean = false,
    /** Pesan sekali tampil untuk snackbar (berhasil atau gagal unduh). */
    val pesanInfo: String? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriKarya: RepositoriKarya,
    private val repositoriAuth: RepositoriAuth,
    private val riwayatBacaan: RiwayatBacaan
) : ViewModel() {

    /** Id dari rute "detail_karya/{idKarya}" (pola praktikum). */
    private val idKarya: Int = checkNotNull(savedStateHandle[DestinasiDetail.idKaryaArg])

    private val _uiState = MutableStateFlow(DetailUiState())
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val karya = repositoriKarya.detailKarya(idKarya)
                _uiState.update { it.copy(karya = karya, sedangMemuat = false) }

                // REQ-18: hanya mahasiswa yang dicatat ke riwayat bacaan.
                val sesi = repositoriAuth.sesi.first()
                if (sesi?.role == "mahasiswa") {
                    // Gagal mencatat riwayat tidak boleh mengganggu tampilan detail.
                    runCatching { riwayatBacaan.catat(sesi.id, karya) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    /** REQ-19: unduh PDF, lalu tampilkan lokasi file sebagai pesan berhasil. */
    fun unduhPdf() {
        val karya = _uiState.value.karya ?: return
        if (_uiState.value.sedangMengunduh) return

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengunduh = true) }
            try {
                val lokasi = repositoriKarya.unduhPdf(karya.id, karya.judul)
                _uiState.update { it.copy(sedangMengunduh = false, pesanInfo = "PDF tersimpan di $lokasi") }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengunduh = false, pesanInfo = pesanError(e)) }
            }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}
