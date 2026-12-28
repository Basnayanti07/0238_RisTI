package com.example.risti.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.view.komponen.DaftarKelola
import com.example.risti.view.komponen.DialogHapusData
import com.example.risti.view.komponen.KartuData
import com.example.risti.view.komponen.PESAN_KOSONG
import com.example.risti.view.komponen.PESAN_TIDAK_DITEMUKAN
import com.example.risti.view.komponen.SheetFormData
import com.example.risti.view.komponen.TampilkanPesan
import com.example.risti.viewmodel.PANJANG_KODE_PT
import com.example.risti.viewmodel.UniversitasAdminViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Tab Universitas di Data Master (SRS 3.12): daftar beserta jumlah mahasiswa dan reviewer (REQ-45),
 * tambah dan ubah lewat bottom sheet (REQ-44), hapus setelah konfirmasi (REQ-46), dan cari (REQ-47).
 */
@Composable
fun TabUniversitas(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: UniversitasAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesan(uiState.pesanInfo, snackbarHostState, viewModel::pesanSudahDitampilkan)

    uiState.form?.let { form ->
        SheetFormData(
            judul = if (uiState.idDiubah == null) "Tambah universitas" else "Ubah universitas",
            error = uiState.errorForm,
            sedangMenyimpan = uiState.sedangMenyimpan,
            onSimpan = viewModel::simpan,
            onBatal = viewModel::tutupForm
        ) {
            OutlinedTextField(
                value = form.kodePt,
                // Hanya angka, maksimal 6 digit (kode PT PDDikti).
                onValueChange = { teks ->
                    val angka = teks.filter { it in '0'..'9' }.take(PANJANG_KODE_PT)
                    viewModel.ubahForm(form.copy(kodePt = angka))
                },
                label = { Text("Kode PT") },
                supportingText = { Text("6 digit sesuai PDDikti") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.nama,
                onValueChange = { viewModel.ubahForm(form.copy(nama = it)) },
                label = { Text("Nama") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.singkatan,
                onValueChange = { viewModel.ubahForm(form.copy(singkatan = it)) },
                label = { Text("Singkatan") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = form.kota,
                onValueChange = { viewModel.ubahForm(form.copy(kota = it)) },
                label = { Text("Kota") },
                singleLine = true,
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
        placeholderCari = "Cari kode PT, nama, atau kota",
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
            keterangan = listOf(
                "Kode PT ${item.kodePt} · ${item.singkatan} · ${item.kota}",
                "${item.jumlahMahasiswa} mahasiswa · ${item.jumlahReviewer} reviewer"
            ),
            onUbah = { viewModel.bukaUbah(item) },
            onHapus = { viewModel.mintaHapus(item) }
        )
    }
}