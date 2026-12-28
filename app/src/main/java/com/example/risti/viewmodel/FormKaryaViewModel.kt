package com.example.risti.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.risti.apiservice.pesanError
import com.example.risti.modeldata.FormKarya
import com.example.risti.modeldata.Referensi
import com.example.risti.repositori.RepositoriKarya
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

/** Batas ukuran PDF: 10 MB (REQ-23, SRS 5.1). */
private const val UKURAN_MAKS_PDF = 10L * 1024 * 1024

/** Isi form yang dibandingkan untuk mengetahui apakah karya benar-benar diubah. */
data class IsiKarya(
    val judul: String,
    val abstrak: String,
    val tahun: String,
    val kategoriId: Int?,
    val jenisId: Int?
)

/** Tahun karya paling awal yang diterima, sama dengan server. */
const val TAHUN_MIN = 1901

/** Seluruh state bottom sheet form unggah dan ubah karya (SRS 4.1). */
data class FormKaryaUiState(
    val modeUbah: Boolean = false,
    val judul: String = "",
    val abstrak: String = "",
    val tahun: String = "",
    val kategori: Referensi? = null,
    val jenis: Referensi? = null,
    val daftarKategori: List<Referensi> = emptyList(),
    val daftarJenis: List<Referensi> = emptyList(),
    /** File PDF yang dipilih; null berarti belum dipilih (atau tetap memakai file lama saat ubah). */
    val berkas: Uri? = null,
    val namaBerkas: String? = null,
    val errorJudul: String? = null,
    val errorAbstrak: String? = null,
    val errorTahun: String? = null,
    val errorKategori: String? = null,
    val errorJenis: String? = null,
    val errorBerkas: String? = null,
    val sedangMemuat: Boolean = true,
    val sedangMenyimpan: Boolean = false,
    /** Pesan gagal dari server, ditampilkan di dalam bottom sheet. */
    val pesanError: String? = null,
    /** Diisi pesan berhasil dari server; bottom sheet lalu ditutup oleh halaman Karya Saya. */
    val pesanBerhasil: String? = null,
    /** Isi karya saat form ubah dibuka; null pada form unggah. */
    val isiAwal: IsiKarya? = null
) {
    /** Isi form sekarang, sudah dirapikan seperti yang akan dikirim. */
    val isiSekarang: IsiKarya
        get() = IsiKarya(Validasi.rapikan(judul), abstrak.trim(), tahun, kategori?.id, jenis?.id)

    /**
     * Form ubah hanya boleh disimpan bila ada yang berubah. Tanpa ini, menekan Simpan perubahan
     * tetap mengembalikan status ke Menunggu (REQ-27), sehingga karya Disetujui hilang dari Beranda.
     */
    val adaPerubahan: Boolean
        get() = !modeUbah || berkas != null || isiAwal == null || isiSekarang != isiAwal
}

class FormKaryaViewModel(private val repositoriKarya: RepositoriKarya) : ViewModel() {

    /** id karya yang diubah; null berarti form unggah karya baru. */
    private var idKarya: Int? = null

    private val _uiState = MutableStateFlow(FormKaryaUiState())
    val uiState: StateFlow<FormKaryaUiState> = _uiState.asStateFlow()

    private var jobMuat: Job? = null

    /**
     * Dipanggil setiap bottom sheet dibuka. Form dikosongkan dulu, karena ViewModel yang sama
     * dipakai ulang selama halaman Karya Saya masih terbuka.
     */
    fun buka(id: Int?) {
        idKarya = id
        _uiState.value = FormKaryaUiState(modeUbah = id != null)
        muatAwal()
    }

    /** Memuat pilihan kategori dan jenis; pada mode ubah sekaligus mengisi form dengan data lama. */
    fun muatAwal() {
        val id = idKarya
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val kategori = repositoriKarya.daftarKategori()
                val jenis = repositoriKarya.daftarJenisKarya()
                _uiState.update { it.copy(daftarKategori = kategori, daftarJenis = jenis) }

                if (id != null) {
                    val karya = repositoriKarya.detailKarya(id)
                    _uiState.update {
                        val terisi = it.copy(
                            judul = karya.judul,
                            abstrak = karya.abstrak,
                            tahun = karya.tahun.toString(),
                            kategori = kategori.firstOrNull { k -> k.id == karya.kategoriId },
                            jenis = jenis.firstOrNull { j -> j.id == karya.jenisId }
                        )
                        terisi.copy(isiAwal = terisi.isiSekarang)
                    }
                }
                _uiState.update { it.copy(sedangMemuat = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanError(e)) }
            }
        }
    }

    /** Judul dibatasi 255 karakter sesuai Kamus Data. */
    fun ubahJudul(v: String) = _uiState.update { it.copy(judul = v.take(Validasi.MAKS_JUDUL), errorJudul = null) }
    fun ubahAbstrak(v: String) = _uiState.update { it.copy(abstrak = v, errorAbstrak = null) }

    /** Tahun hanya menerima angka, maksimal 4 digit. */
    fun ubahTahun(v: String) {
        if (v.length <= 4 && v.all { it.isDigit() }) {
            _uiState.update { it.copy(tahun = v, errorTahun = null) }
        }
    }

    fun pilihKategori(k: Referensi) = _uiState.update { it.copy(kategori = k, errorKategori = null) }
    fun pilihJenis(j: Referensi) = _uiState.update { it.copy(jenis = j, errorJenis = null) }

    /**
     * REQ-23: pemilih file sudah dibatasi ke PDF; di sini ukurannya diperiksa.
     * nama dan ukuran dibaca halaman dari ContentResolver, karena ViewModel tidak memegang Context.
     */
    fun pilihBerkas(uri: Uri, nama: String, ukuran: Long) {
        if (ukuran > UKURAN_MAKS_PDF) {
            _uiState.update {
                it.copy(berkas = null, namaBerkas = null, errorBerkas = "Ukuran file maksimal 10 MB")
            }
        } else {
            _uiState.update { it.copy(berkas = uri, namaBerkas = nama, errorBerkas = null) }
        }
    }

    /** Pesan berhasil sudah diteruskan ke halaman Karya Saya. */
    fun berhasilSudahDiteruskan() {
        _uiState.update { it.copy(pesanBerhasil = null) }
    }

    /** REQ-23: semua field wajib; file PDF wajib saat unggah dan opsional saat ubah (REQ-27). */
    fun simpan() {
        val s = _uiState.value
        val tahunSekarang = Calendar.getInstance().get(Calendar.YEAR)
        val tahun = s.tahun.toIntOrNull()

        if (!s.adaPerubahan) return

        val judul = Validasi.rapikan(s.judul)
        val abstrak = s.abstrak.trim()

        // Judul dan abstrak boleh memakai tanda baca, tetapi harus bermakna: ada jumlah huruf minimal.
        val errorJudul = Validasi.pesanTeks(
            judul, "Judul", Validasi.MAKS_JUDUL, Validasi.MIN_JUDUL, Validasi.MIN_HURUF_JUDUL
        )
        val errorAbstrak = Validasi.pesanTeks(
            abstrak, "Abstrak", Int.MAX_VALUE, Validasi.MIN_ABSTRAK, Validasi.MIN_HURUF_ABSTRAK
        )
        val errorTahun = when {
            s.tahun.isBlank() -> "Tahun wajib diisi"
            tahun == null || s.tahun.length != 4 || tahun < TAHUN_MIN || tahun > tahunSekarang ->
                "Tahun harus $TAHUN_MIN sampai $tahunSekarang"
            else -> null
        }
        val errorKategori = if (s.kategori == null) "Pilih kategori" else null
        val errorJenis = if (s.jenis == null) "Pilih jenis karya" else null
        val errorBerkas = if (!s.modeUbah && s.berkas == null) "File PDF wajib dipilih" else s.errorBerkas

        if (listOf(errorJudul, errorAbstrak, errorTahun, errorKategori, errorJenis, errorBerkas).any { it != null }) {
            _uiState.update {
                it.copy(
                    errorJudul = errorJudul,
                    errorAbstrak = errorAbstrak,
                    errorTahun = errorTahun,
                    errorKategori = errorKategori,
                    errorJenis = errorJenis,
                    errorBerkas = errorBerkas
                )
            }
            return
        }

        val form = FormKarya(
            judul = judul,
            abstrak = abstrak,
            tahun = tahun!!,
            kategoriId = s.kategori!!.id,
            jenisId = s.jenis!!.id
        )

        val id = idKarya
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                val pesan = if (id != null) {
                    repositoriKarya.ubahKarya(id, form, s.berkas)
                } else {
                    repositoriKarya.unggahKarya(form, s.berkas!!)
                }
                _uiState.update { it.copy(sedangMenyimpan = false, pesanBerhasil = pesan) }
            } catch (e: Exception) {
                // Contoh: "Belum ada reviewer di universitas" (REQ-25) atau "File harus berformat PDF".
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = pesanError(e)) }
            }
        }
    }
}