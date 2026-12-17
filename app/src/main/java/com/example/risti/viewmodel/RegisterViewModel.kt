package com.example.risti.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.RegisterRequest
import com.example.risti.modeldata.Universitas
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Register. */
data class RegisterUiState(
    val nama: String = "",
    val nim: String = "",
    val universitas: Universitas? = null,
    val email: String = "",
    val password: String = "",
    val errorNama: String? = null,
    val errorNim: String? = null,
    val errorUniversitas: String? = null,
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val daftarUniversitas: List<Universitas> = emptyList(),
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    /** Pesan berhasil dari server; jika terisi, halaman kembali ke Login (REQ-03). */
    val pesanBerhasil: String? = null
)

class RegisterViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    init {
        muatUniversitas()
    }

    /** REQ-01: daftar universitas hasil impor PDDikti untuk dropdown. */
    fun muatUniversitas() {
        viewModelScope.launch {
            try {
                val daftar = repositoriAuth.daftarUniversitas()
                _uiState.update { it.copy(daftarUniversitas = daftar) }
            } catch (e: Exception) {
                _uiState.update { it.copy(pesanError = pesanError(e)) }
            }
        }
    }

    fun ubahNama(nama: String) {
        _uiState.update { it.copy(nama = nama, errorNama = null) }
    }

    fun ubahNim(nim: String) {
        _uiState.update { it.copy(nim = nim, errorNim = null) }
    }

    fun pilihUniversitas(universitas: Universitas) {
        _uiState.update { it.copy(universitas = universitas, errorUniversitas = null) }
    }

    fun ubahEmail(email: String) {
        _uiState.update { it.copy(email = email, errorEmail = null) }
    }

    fun ubahPassword(password: String) {
        _uiState.update { it.copy(password = password, errorPassword = null) }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanError = null) }
    }

    /** REQ-02: tolak data tidak valid, lalu REQ-03: simpan akun mahasiswa di server. */
    fun daftar() {
        val state = _uiState.value
        val nama = state.nama.trim()
        val nim = state.nim.trim()
        val email = state.email.trim()
        val universitas = state.universitas

        val errorNama = if (nama.isEmpty()) "Nama wajib diisi" else null
        val errorNim = when {
            nim.isEmpty() -> "NIM wajib diisi"
            !nim.all { it in '0'..'9' } -> "NIM harus berupa angka"
            nim.length > 11 -> "NIM maksimal 11 digit"
            else -> null
        }
        val errorUniversitas = if (universitas == null) "Pilih universitas" else null
        val errorEmail = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val errorPassword = when {
            state.password.isEmpty() -> "Password wajib diisi"
            state.password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }

        if (universitas == null ||
            listOf(errorNama, errorNim, errorEmail, errorPassword).any { it != null }
        ) {
            _uiState.update {
                it.copy(
                    errorNama = errorNama,
                    errorNim = errorNim,
                    errorUniversitas = errorUniversitas,
                    errorEmail = errorEmail,
                    errorPassword = errorPassword
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val pesan = repositoriAuth.register(
                    RegisterRequest(
                        nama = nama,
                        nim = nim,
                        universitasId = universitas.id,
                        email = email,
                        password = state.password
                    )
                )
                _uiState.update { it.copy(sedangMemuat = false, pesanBerhasil = pesan) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }
}