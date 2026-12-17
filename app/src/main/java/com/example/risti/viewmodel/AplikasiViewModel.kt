package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** State tingkat aplikasi: peran pengguna yang sedang login, untuk menu bawah. */
class AplikasiViewModel(repositoriAuth: RepositoriAuth) : ViewModel() {

    /** null jika belum login atau sesi sudah dihapus. */
    val peran: StateFlow<String?> = repositoriAuth.sesi
        .map { it?.role }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )
}