package com.example.risti.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Login. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val sedangMemuat: Boolean = false,
    /** Pesan dari server untuk snackbar; dikosongkan lagi setelah ditampilkan. */
    val pesanError: String? = null,
    /** Diisi peran pengguna setelah login berhasil; dipakai untuk membuka halaman awal (REQ-07). */
    val peranBerhasil: String? = null
)

class LoginViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun ubahEmail(email: String) {
        _uiState.update { it.copy(email = email, errorEmail = null) }
    }

    fun ubahPassword(password: String) {
        _uiState.update { it.copy(password = password, errorPassword = null) }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanError = null) }
    }

    /** REQ-05: validasi email dan password, lalu REQ-06..07: login ke server. */
    fun masuk() {
        val state = _uiState.value
        val email = state.email.trim()

        val errorEmail = when {
            email.isEmpty() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val errorPassword = if (state.password.isEmpty()) "Password wajib diisi" else null

        if (errorEmail != null || errorPassword != null) {
            _uiState.update { it.copy(errorEmail = errorEmail, errorPassword = errorPassword) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true) }
            try {
                val sesi = repositoriAuth.login(email, state.password)
                _uiState.update { it.copy(sedangMemuat = false, peranBerhasil = sesi.role) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }
}