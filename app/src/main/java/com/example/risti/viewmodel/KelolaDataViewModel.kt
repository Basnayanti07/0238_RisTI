package com.example.risti.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * State bersama halaman kelola data admin (SRS 4.1): daftar dengan pencarian,
 * form tambah/ubah di bottom sheet, dan dialog konfirmasi Hapus data.
 *
 * T = jenis data di daftar (misalnya UniversitasAdmin), F = isi form (misalnya FormUniversitas).
 */
data class KelolaUiState<T, F>(
    val kataKunci: String = "",
    val daftar: List<T> = emptyList(),
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null,
    /** Isi form bottom sheet; null berarti bottom sheet tertutup. */
    val form: F? = null,
    /** id data yang sedang diubah; null berarti form tambah. */
    val idDiubah: Int? = null,
    /** Pesan gagal di dalam bottom sheet, baik dari pemeriksaan aplikasi maupun dari server. */
    val errorForm: String? = null,
    /** Nama kolom yang salah; pesannya tampil di bawah kolom itu. null = pesan umum di atas form. */
    val kolomError: String? = null,
    /** Isi form saat tombol ubah ditekan, untuk mengetahui apakah ada perubahan. */
    val formAwal: F? = null,
    /** Data yang ditanyakan di dialog Hapus data. */
    val akanDihapus: T? = null,
    val sedangMenyimpan: Boolean = false,
    /** Pesan berhasil atau gagal untuk snackbar. */
    val pesanInfo: String? = null
) {
    /** Form tambah selalu boleh disimpan; form ubah hanya bila isinya berbeda dari data lama. */
    val adaPerubahan: Boolean
        get() = idDiubah == null || form != formAwal

    /** Pesan untuk satu kolom, atau null jika kolom itu tidak salah. */
    fun errorKolom(kolom: String): String? = errorForm.takeIf { kolomError == kolom }

    /** Pesan yang tidak terkait kolom tertentu, misalnya penolakan dari server (409). */
    val errorUmum: String?
        get() = errorForm.takeIf { kolomError == null }
}

/** Hasil pemeriksaan form: kolom yang salah dan pesannya. */
data class ErrorKolom(val kolom: String, val pesan: String)

/**
 * Logika yang sama untuk tab Universitas, Reviewer, Kategori, Jenis Karya, dan menu Pilihan.
 * Setiap turunan cukup menjelaskan cara memuat, menyimpan, menghapus, dan memeriksa form.
 */
abstract class KelolaDataViewModel<T, F>(private val formKosong: F) : ViewModel() {

    private val _uiState = MutableStateFlow(KelolaUiState<T, F>())
    val uiState: StateFlow<KelolaUiState<T, F>> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /** Mengambil daftar dari server; q null berarti tanpa pencarian. */
    protected abstract suspend fun ambilDaftar(q: String?): List<T>

    /** Menambah (id null) atau mengubah data; mengembalikan pesan berhasil dari server. */
    protected abstract suspend fun kirim(id: Int?, form: F): String

    /** Menghapus data; mengembalikan pesan berhasil dari server. */
    protected abstract suspend fun hapusData(item: T): String

    protected abstract fun idDari(item: T): Int

    /** Isi form saat tombol ubah ditekan. */
    protected abstract fun formDari(item: T): F

    /** Kolom yang salah beserta pesannya, atau null jika form boleh dikirim. */
    protected abstract fun periksa(form: F, tambah: Boolean): ErrorKolom?

    /** Dipanggil setiap halaman tampil, agar data selalu terbaru. */
    fun muat() = jalankan(jeda = 0L)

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
                val hasil = ambilDaftar(_uiState.value.kataKunci.trim().ifBlank { null })
                _uiState.update { it.copy(daftar = hasil, sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    // ---------------- Tambah dan ubah lewat bottom sheet ----------------

    open fun bukaTambah() {
        _uiState.update {
            it.copy(form = formKosong, formAwal = null, idDiubah = null, errorForm = null, kolomError = null)
        }
    }

    open fun bukaUbah(item: T) {
        val awal = formDari(item)
        _uiState.update {
            it.copy(form = awal, formAwal = awal, idDiubah = idDari(item), errorForm = null, kolomError = null)
        }
    }

    fun ubahForm(form: F) {
        _uiState.update { it.copy(form = form, errorForm = null, kolomError = null) }
    }

    fun tutupForm() {
        _uiState.update {
            it.copy(form = null, formAwal = null, idDiubah = null, errorForm = null, kolomError = null)
        }
    }

    fun simpan() {
        val state = _uiState.value
        val form = state.form ?: return
        val id = state.idDiubah

        // Form ubah tanpa perubahan tidak dikirim ke server.
        if (!state.adaPerubahan) return

        periksa(form, tambah = id == null)?.let { error ->
            _uiState.update { it.copy(errorForm = error.pesan, kolomError = error.kolom) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, errorForm = null, kolomError = null) }
            try {
                val pesan = kirim(id, form)
                _uiState.update {
                    it.copy(sedangMenyimpan = false, form = null, formAwal = null, idDiubah = null, pesanInfo = pesan)
                }
                muat()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Bottom sheet tetap terbuka agar isian bisa diperbaiki (misalnya nama sudah ada).
                _uiState.update { it.copy(sedangMenyimpan = false, errorForm = pesanError(e)) }
            }
        }
    }

    // ---------------- Hapus setelah konfirmasi ----------------

    fun mintaHapus(item: T) {
        _uiState.update { it.copy(akanDihapus = item) }
    }

    fun batalHapus() {
        _uiState.update { it.copy(akanDihapus = null) }
    }

    fun hapus() {
        val item = _uiState.value.akanDihapus ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true) }
            try {
                val pesan = hapusData(item)
                _uiState.update { it.copy(sedangMenyimpan = false, akanDihapus = null, pesanInfo = pesan) }
                muat()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Misalnya 409: data masih dipakai (BR-10). Pesan dari server tampil di snackbar.
                _uiState.update {
                    it.copy(sedangMenyimpan = false, akanDihapus = null, pesanInfo = pesanError(e))
                }
            }
        }
    }

    fun pesanSudahDitampilkan() {
        _uiState.update { it.copy(pesanInfo = null) }
    }
}