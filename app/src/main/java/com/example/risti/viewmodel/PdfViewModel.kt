package com.example.risti.viewmodel

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.repositori.RepositoriReview
import com.example.risti.view.route.DestinasiPdf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** State pembaca PDF. */
data class PdfUiState(
    val jumlahHalaman: Int = 0,
    val sedangMemuat: Boolean = true,
    val pesanError: String? = null
)

/**
 * REQ-38: membuka berkas PDF karya di dalam aplikasi dengan PdfRenderer bawaan Android,
 * tanpa library tambahan. Halaman digambar satu per satu saat akan tampil di layar.
 */
class PdfViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriReview: RepositoriReview
) : ViewModel() {

    private val idKarya: Int = checkNotNull(savedStateHandle[DestinasiPdf.idKaryaArg])

    private val _uiState = MutableStateFlow(PdfUiState())
    val uiState: StateFlow<PdfUiState> = _uiState.asStateFlow()

    private var berkas: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null

    /** PdfRenderer hanya boleh menggambar satu halaman pada satu waktu. */
    private val kunci = Mutex()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val file = repositoriReview.unduhPdfSementara(idKarya)
                val jumlah = withContext(Dispatchers.IO) {
                    kunci.withLock {
                        tutup()
                        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                        berkas = pfd
                        PdfRenderer(pfd).also { renderer = it }.pageCount
                    }
                }
                _uiState.update { it.copy(jumlahHalaman = jumlah, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(sedangMemuat = false, pesanError = pesanError(e))
                }
            }
        }
    }

    /** Menggambar satu halaman selebar layar; dipanggil dari halaman saat item tampil. */
    suspend fun gambarHalaman(indeks: Int, lebarPx: Int): Bitmap? = withContext(Dispatchers.IO) {
        kunci.withLock {
            val r = renderer ?: return@withLock null
            val halaman = r.openPage(indeks)
            try {
                val tinggiPx = (lebarPx.toFloat() * halaman.height / halaman.width).toInt()
                val gambar = Bitmap.createBitmap(lebarPx, tinggiPx, Bitmap.Config.ARGB_8888)
                gambar.eraseColor(Color.WHITE)
                halaman.render(gambar, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                gambar
            } finally {
                halaman.close()
            }
        }
    }

    private fun tutup() {
        renderer?.close()
        berkas?.close()
        renderer = null
        berkas = null
    }

    override fun onCleared() {
        tutup()
    }
}