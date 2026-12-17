package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Status pemeriksaan sesi saat aplikasi dibuka (pola sealed interface praktikum). */
sealed interface StatusSplash {
    object Memeriksa : StatusSplash
    /** peran null berarti belum ada sesi tersimpan. */
    data class Selesai(val peran: String?) : StatusSplash
}

class SplashViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    private val _status = MutableStateFlow<StatusSplash>(StatusSplash.Memeriksa)
    val status: StateFlow<StatusSplash> = _status.asStateFlow()

    init {
        // REQ-04: baca sesi tersimpan di DataStore satu kali.
        viewModelScope.launch {
            val sesi = repositoriAuth.sesi.first()
            _status.value = StatusSplash.Selesai(sesi?.role)
        }
    }
}