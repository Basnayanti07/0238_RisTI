package com.example.risti.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.ReferensiAdmin
import com.example.risti.view.komponen.DaftarKelola
import com.example.risti.view.komponen.DialogHapusData
import com.example.risti.view.komponen.KartuData
import com.example.risti.view.komponen.KolomForm
import com.example.risti.view.komponen.PESAN_KOSONG
import com.example.risti.view.komponen.PESAN_TIDAK_DITEMUKAN
import com.example.risti.view.komponen.SheetFormData
import com.example.risti.view.komponen.TampilkanPesan
import com.example.risti.viewmodel.JenisKaryaAdminViewModel
import com.example.risti.viewmodel.KategoriAdminViewModel
import com.example.risti.viewmodel.ReferensiAdminViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Tab Kategori (SRS 3.14, REQ-53..56). Kartu menampilkan jumlah karya (REQ-54) dan jumlah
 * reviewer yang berkeahlian kategori itu, karena keduanya menghalangi penghapusan (BR-10).
 */
@Composable
fun TabKategori(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: KategoriAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    TabReferensi(
        viewModel = viewModel,
        namaData = "kategori",
        keteranganKartu = { "${it.jumlahKarya} karya · keahlian ${it.jumlahReviewer} reviewer" },
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/** Tab Jenis Karya (SRS 3.15, REQ-57..60). Kartu menampilkan jumlah karya (REQ-58). */
@Composable
fun TabJenisKarya(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: JenisKaryaAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    TabReferensi(
        viewModel = viewModel,
        namaData = "jenis karya",
        keteranganKartu = { "${it.jumlahKarya} karya" },
        snackbarHostState = snackbarHostState,
        modifier = modifier
    )
}

/**
 * Isi tab Kategori dan Jenis Karya yang sama bentuknya: daftar beserta jumlah karya,
 * tambah dan ubah nama lewat bottom sheet, hapus setelah konfirmasi, dan cari berdasarkan nama.
 */
@Composable
private fun TabReferensi(
    viewModel: ReferensiAdminViewModel,
    namaData: String,
    keteranganKartu: (ReferensiAdmin) -> String,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesan(uiState.pesanInfo, snackbarHostState, viewModel::pesanSudahDitampilkan)

    uiState.form?.let { nama ->
        SheetFormData(
            judul = if (uiState.idDiubah == null) "Tambah $namaData" else "Ubah $namaData",
            error = uiState.errorUmum,
            sedangMenyimpan = uiState.sedangMenyimpan,
            onSimpan = viewModel::simpan,
            onBatal = viewModel::tutupForm,
            bisaSimpan = uiState.adaPerubahan
        ) {
            KolomForm(
                value = nama,
                onValueChange = viewModel::ubahForm,
                label = "Nama",
                error = uiState.errorKolom(ReferensiAdminViewModel.KOLOM_NAMA),
                teksBantuan = "Hanya huruf, minimal 3 huruf",
                maks = viewModel.maksNama,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    uiState.akanDihapus?.let { item ->
        DialogHapusData(
            pesan = "\"${item.nama}\" akan dihapus.",
            sedangMenghapus = uiState.sedangMenyimpan,
            onHapus = viewModel::hapus,
            onBatal = viewModel::batalHapus
        )
    }

    DaftarKelola(
        state = uiState,
        placeholderCari = "Cari $namaData",
        pesanKosong = PESAN_KOSONG,
        pesanTidakDitemukan = PESAN_TIDAK_DITEMUKAN,
        kunci = { it.id },
        onCari = viewModel::ubahKataKunci,
        onMuatUlang = viewModel::muat,
        onTambah = viewModel::bukaTambah,
        modifier = modifier
    ) { item ->
        KartuData(
            judul = item.nama,
            keterangan = listOf(keteranganKartu(item)),
            onUbah = { viewModel.bukaUbah(item) },
            onHapus = { viewModel.mintaHapus(item) }
        )
    }
}