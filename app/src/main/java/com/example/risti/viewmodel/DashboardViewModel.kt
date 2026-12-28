package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.Statistik
import com.example.risti.repositori.RepositoriAdmin
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Dashboard admin. */
data class DashboardUiState(
    /** Nama akun admin dari sesi login, untuk sapaan "Masuk sebagai". */
    val namaAdmin: String = "",
    val statistik: Statistik? = null,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
)

class DashboardViewModel(
    private val repositoriAdmin: RepositoriAdmin,
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /** REQ-42, REQ-43: dipanggil setiap kali halaman Dashboard dibuka. */
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            val nama = repositoriAuth.sesi.first()?.nama.orEmpty()
            try {
                val hasil = repositoriAdmin.statistik()
                _uiState.update { it.copy(namaAdmin = nama, statistik = hasil, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(namaAdmin = nama, sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }
}