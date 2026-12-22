package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.repositori.RepositoriAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** State tingkat aplikasi: peran pengguna yang sedang login (menu bawah) dan aksi Keluar. */
class AplikasiViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    /** null jika belum login atau sesi sudah dihapus. */
    val peran: StateFlow<String?> = repositoriAuth.sesi
        .map { it?.role }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = null
        )

    /** REQ-10: hapus refresh token di server, lalu token dan data sesi di perangkat. */
    fun keluar() {
        viewModelScope.launch { repositoriAuth.logout() }
    }
}