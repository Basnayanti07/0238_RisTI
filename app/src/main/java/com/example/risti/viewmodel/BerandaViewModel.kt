package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.Referensi
import com.example.risti.modeldata.Universitas
import com.example.risti.repositori.RepositoriAuth
import com.example.risti.repositori.RepositoriKarya
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seluruh state halaman Beranda. */
data class BerandaUiState(
    /** Nama pengguna untuk sapaan (REQ-12). */
    val nama: String = "",
    val kataKunci: String = "",
    val universitasDipilih: Universitas? = null,
    val jenisDipilih: Referensi? = null,
    val kategoriDipilih: Referensi? = null,
    /** Pilihan dropdown filter (REQ-13). */
    val daftarUniversitas: List<Universitas> = emptyList(),
    val daftarJenis: List<Referensi> = emptyList(),
    val daftarKategori: List<Referensi> = emptyList(),
    val banner: List<KaryaPilihan> = emptyList(),
    val karya: List<Karya> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
) {
    /** true jika pengguna sedang mencari atau menyaring, bukan melihat Beranda awal. */
    val sedangMencari: Boolean
        get() = kataKunci.isNotBlank() || universitasDipilih != null ||
                jenisDipilih != null || kategoriDipilih != null
}

class BerandaViewModel(
    private val repositoriKarya: RepositoriKarya,
    private val repositoriAuth: RepositoriAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(BerandaUiState())
    val uiState: StateFlow<BerandaUiState> = _uiState.asStateFlow()

    /** Hanya satu permintaan daftar karya yang berjalan; yang lama dibatalkan. */
    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            val nama = repositoriAuth.sesi.first()?.nama.orEmpty()
            _uiState.update { it.copy(nama = nama) }
        }
        muatUlang()
    }

    /** Memuat banner, pilihan filter, dan daftar karya. Dipakai saat dibuka dan tombol muat ulang. */
    fun muatUlang() {
        jalankan(jeda = 0L, termasukReferensi = true)
    }

    /** REQ-13: pencarian judul atau penulis; jeda 400 ms agar server tidak dipanggil tiap huruf. */
    fun ubahKataKunci(kataKunci: String) {
        _uiState.update { it.copy(kataKunci = kataKunci) }
        jalankan(jeda = 400L, termasukReferensi = false)
    }

    fun pilihUniversitas(universitas: Universitas?) {
        _uiState.update { it.copy(universitasDipilih = universitas) }
        jalankan(jeda = 0L, termasukReferensi = false)
    }

    fun pilihJenis(jenis: Referensi?) {
        _uiState.update { it.copy(jenisDipilih = jenis) }
        jalankan(jeda = 0L, termasukReferensi = false)
    }

    fun pilihKategori(kategori: Referensi?) {
        _uiState.update { it.copy(kategoriDipilih = kategori) }
        jalankan(jeda = 0L, termasukReferensi = false)
    }

    private fun jalankan(jeda: Long, termasukReferensi: Boolean) {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(jeda)
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                if (termasukReferensi) {
                    val banner = repositoriKarya.karyaPilihan()
                    val universitas = repositoriAuth.daftarUniversitas()
                    val jenis = repositoriKarya.daftarJenisKarya()
                    val kategori = repositoriKarya.daftarKategori()
                    _uiState.update {
                        it.copy(
                            banner = banner,
                            daftarUniversitas = universitas,
                            daftarJenis = jenis,
                            daftarKategori = kategori
                        )
                    }
                }
                val s = _uiState.value
                val hasil = repositoriKarya.daftarKarya(
                    q = s.kataKunci.trim().ifBlank { null },
                    universitasId = s.universitasDipilih?.id,
                    jenisId = s.jenisDipilih?.id,
                    kategoriId = s.kategoriDipilih?.id
                )
                _uiState.update { it.copy(karya = hasil, sedangMemuat = false) }
            } catch (e: CancellationException) {
                // Dibatalkan karena pengguna mengetik lagi: bukan error.
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }
}