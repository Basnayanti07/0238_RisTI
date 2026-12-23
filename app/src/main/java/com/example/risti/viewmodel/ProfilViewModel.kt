package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.local.EntriRiwayat
import com.example.risti.local.RiwayatBacaan
import com.example.risti.local.SesiPengguna
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Jumlah riwayat yang ditampilkan di Profil (REQ-35). */
private const val JUMLAH_RIWAYAT = 5

/** Seluruh state halaman Profil. */
data class ProfilUiState(
    /** Data akun dari DataStore yang disimpan saat login (REQ-34). */
    val sesi: SesiPengguna? = null,
    val riwayat: List<EntriRiwayat> = emptyList(),
    val pesanInfo: String? = null
)

class ProfilViewModel(
    private val repositoriAuth: RepositoriAuth,
    private val riwayatBacaan: RiwayatBacaan
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    /** Dipanggil setiap halaman tampil, agar karya yang baru dibuka langsung masuk riwayat. */
    fun muat() {
        viewModelScope.launch {
            val sesi = repositoriAuth.sesi.first() ?: return@launch
            // REQ-35: baca file riwayat.json milik akun ini, ambil lima terakhir.
            val riwayat = riwayatBacaan.daftar(sesi.id).take(JUMLAH_RIWAYAT)
            _uiState.update { it.copy(sesi = sesi, riwayat = riwayat) }
        }
    }

    /** REQ-36: kosongkan file riwayat. */
    fun bersihkanRiwayat() {
        val sesi = _uiState.value.sesi ?: return
        viewModelScope.launch {
            riwayatBacaan.bersihkan(sesi.id)
            _uiState.update { it.copy(riwayat = emptyList(), pesanInfo = "Riwayat bacaan dibersihkan") }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}