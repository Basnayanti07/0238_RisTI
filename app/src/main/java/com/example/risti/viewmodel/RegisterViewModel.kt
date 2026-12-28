package com.example.risti.viewmodel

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
    val konfirmasiPassword: String = "",
    val errorNama: String? = null,
    val errorNim: String? = null,
    val errorUniversitas: String? = null,
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val errorKonfirmasi: String? = null,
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

    /** NIM hanya bisa diketik angka, maksimal 11 digit (Kamus Data: CHAR(11)). */
    fun ubahNim(nim: String) {
        val angka = nim.filter { it in '0'..'9' }.take(Validasi.MAKS_NIM)
        _uiState.update { it.copy(nim = angka, errorNim = null) }
    }

    fun pilihUniversitas(universitas: Universitas) {
        _uiState.update { it.copy(universitas = universitas, errorUniversitas = null) }
    }

    fun ubahEmail(email: String) {
        _uiState.update { it.copy(email = email, errorEmail = null) }
    }

    fun ubahPassword(password: String) {
        _uiState.update { it.copy(password = password, errorPassword = null, errorKonfirmasi = null) }
    }

    fun ubahKonfirmasiPassword(konfirmasi: String) {
        _uiState.update { it.copy(konfirmasiPassword = konfirmasi, errorKonfirmasi = null) }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanError = null) }
    }

    /** REQ-02: tolak data tidak valid, lalu REQ-03: simpan akun mahasiswa di server. */
    fun daftar() {
        val state = _uiState.value
        val nama = Validasi.rapikan(state.nama)
        val nim = state.nim.trim()
        val email = state.email.trim()
        val universitas = state.universitas

        // Nama hanya huruf (boleh titik, koma, apostrof, strip), minimal 3 huruf.
        val errorNama = Validasi.pesanNama(nama)
        val errorNim = when {
            nim.isEmpty() -> "NIM wajib diisi"
            !Validasi.hanyaAngka(nim) -> "NIM harus berupa angka"
            nim.length > Validasi.MAKS_NIM -> "NIM maksimal ${Validasi.MAKS_NIM} digit"
            else -> null
        }
        val errorUniversitas = if (universitas == null) "Pilih universitas" else null
        val errorEmail = Validasi.pesanEmail(email)
        val errorPassword = Validasi.pesanPassword(state.password)
        val errorKonfirmasi = Validasi.pesanKonfirmasi(state.password, state.konfirmasiPassword)

        if (universitas == null ||
            listOf(errorNama, errorNim, errorEmail, errorPassword, errorKonfirmasi).any { it != null }
        ) {
            _uiState.update {
                it.copy(
                    errorNama = errorNama,
                    errorNim = errorNim,
                    errorUniversitas = errorUniversitas,
                    errorEmail = errorEmail,
                    errorPassword = errorPassword,
                    errorKonfirmasi = errorKonfirmasi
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