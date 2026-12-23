package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.Koleksi
import com.example.risti.repositori.RepositoriKoleksi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Koleksi. */
data class KoleksiUiState(
    val kataKunci: String = "",
    val koleksi: List<Koleksi> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    /** Item yang catatannya sedang diubah; bottom sheet terbuka jika tidak null (REQ-32). */
    val koleksiDiedit: Koleksi? = null,
    val teksCatatan: String = "",
    /** Item yang ditanyakan di dialog konfirmasi hapus (REQ-32). */
    val koleksiAkanDihapus: Koleksi? = null,
    val sedangMenyimpan: Boolean = false,
    val pesanInfo: String? = null
)

class KoleksiViewModel(private val repositoriKoleksi: RepositoriKoleksi) : ViewModel() {

    private val _uiState = MutableStateFlow(KoleksiUiState())
    val uiState: StateFlow<KoleksiUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /** Dipanggil setiap halaman tampil, agar karya yang baru disimpan dari Detail ikut terlihat. */
    fun muat() = jalankan(jeda = 0L)

    /** REQ-33: cari berdasarkan judul karya. */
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
                val hasil = repositoriKoleksi.daftar(_uiState.value.kataKunci.trim().ifBlank { null })
                _uiState.update { it.copy(koleksi = hasil, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    // ---------------- REQ-32: ubah catatan lewat bottom sheet ----------------

    fun mulaiUbahCatatan(koleksi: Koleksi) {
        _uiState.update { it.copy(koleksiDiedit = koleksi, teksCatatan = koleksi.catatan) }
    }

    fun ubahTeksCatatan(teks: String) {
        if (teks.length <= 1000) _uiState.update { it.copy(teksCatatan = teks) }
    }

    fun batalUbahCatatan() {
        _uiState.update { it.copy(koleksiDiedit = null, teksCatatan = "") }
    }

    fun simpanCatatan() {
        val item = _uiState.value.koleksiDiedit ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                val pesan = repositoriKoleksi.ubahCatatan(item.id, _uiState.value.teksCatatan.trim())
                _uiState.update {
                    it.copy(sedangMenyimpan = false, koleksiDiedit = null, teksCatatan = "", pesanInfo = pesan)
                }
                muat()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanInfo = pesanError(e)) }
            }
        }
    }

    // ---------------- REQ-32: hapus setelah konfirmasi ----------------

    fun mintaHapus(koleksi: Koleksi) {
        _uiState.update { it.copy(koleksiAkanDihapus = koleksi) }
    }

    fun batalHapus() {
        _uiState.update { it.copy(koleksiAkanDihapus = null) }
    }

    fun hapus() {
        val item = _uiState.value.koleksiAkanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                val pesan = repositoriKoleksi.hapus(item.id)
                _uiState.update {
                    it.copy(sedangMenyimpan = false, koleksiAkanDihapus = null, pesanInfo = pesan)
                }
                muat()
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMenyimpan = false, koleksiAkanDihapus = null, pesanInfo = pesanError(e))
                }
            }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}