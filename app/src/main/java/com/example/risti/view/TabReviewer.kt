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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.view.komponen.DaftarKelola
import com.example.risti.view.komponen.DialogHapusData
import com.example.risti.view.komponen.KartuData
import com.example.risti.view.komponen.KolomForm
import com.example.risti.view.komponen.KolomPassword
import com.example.risti.view.komponen.PESAN_KOSONG
import com.example.risti.view.komponen.PESAN_TIDAK_DITEMUKAN
import com.example.risti.view.komponen.PilihanDropdown
import com.example.risti.view.komponen.SheetFormData
import com.example.risti.view.komponen.TampilkanPesan
import com.example.risti.viewmodel.PANJANG_NIDN
import com.example.risti.viewmodel.ReviewerAdminViewModel
import com.example.risti.viewmodel.Validasi
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Tab Reviewer di Data Master (SRS 3.13): daftar beserta universitas dan keahlian (REQ-50),
 * tambah dan ubah beserta akun login (REQ-48, REQ-49), hapus setelah konfirmasi (REQ-51),
 * dan cari berdasarkan nama, NIDN, atau universitas (REQ-52).
 */
@Composable
fun TabReviewer(
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    viewModel: ReviewerAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val pilihanUniversitas by viewModel.pilihanUniversitas.collectAsState()
    val pilihanKategori by viewModel.pilihanKategori.collectAsState()

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesan(uiState.pesanInfo, snackbarHostState, viewModel::pesanSudahDitampilkan)

    uiState.form?.let { form ->
        val tambah = uiState.idDiubah == null
        SheetFormData(
            judul = if (tambah) "Tambah reviewer" else "Ubah reviewer",
            error = uiState.errorUmum,
            sedangMenyimpan = uiState.sedangMenyimpan,
            onSimpan = viewModel::simpan,
            onBatal = viewModel::tutupForm,
            bisaSimpan = uiState.adaPerubahan
        ) {
            KolomForm(
                value = form.nama,
                onValueChange = { viewModel.ubahForm(form.copy(nama = it)) },
                label = "Nama",
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_NAMA),
                teksBantuan = "Boleh dengan gelar, contoh Dr. Ahmad, M.Kom.",
                maks = Validasi.MAKS_NAMA,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth()
            )
            KolomForm(
                value = form.nidn,
                onValueChange = { teks ->
                    viewModel.ubahForm(form.copy(nidn = teks.filter { it in '0'..'9' }.take(PANJANG_NIDN)))
                },
                label = "NIDN",
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_NIDN),
                teksBantuan = "10 digit angka",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            PilihanDropdown(
                label = "Universitas",
                daftar = pilihanUniversitas,
                terpilih = pilihanUniversitas.firstOrNull { it.id == form.universitasId },
                teks = { it.nama },
                onPilih = { viewModel.ubahForm(form.copy(universitasId = it.id)) },
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_UNIVERSITAS),
                modifier = Modifier.fillMaxWidth()
            )
            // Keahlian berupa kategori karya; dipakai server untuk menentukan reviewer (BR-12).
            PilihanDropdown(
                label = "Keahlian (kategori)",
                daftar = pilihanKategori,
                terpilih = pilihanKategori.firstOrNull { it.id == form.kategoriId },
                teks = { it.nama },
                onPilih = { viewModel.ubahForm(form.copy(kategoriId = it.id)) },
                teksBantuan = "Dipakai sistem untuk menentukan reviewer",
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_KEAHLIAN),
                modifier = Modifier.fillMaxWidth()
            )
            KolomForm(
                value = form.email,
                onValueChange = { viewModel.ubahForm(form.copy(email = it.trim())) },
                label = "Email login",
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_EMAIL),
                maks = Validasi.MAKS_EMAIL,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            KolomPassword(
                value = form.password,
                onValueChange = { viewModel.ubahForm(form.copy(password = it)) },
                label = "Password",
                error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_PASSWORD),
                teksBantuan = if (tambah) "Minimal 8 karakter" else "Kosongkan jika tidak diganti",
                modifier = Modifier.fillMaxWidth()
            )
            // Konfirmasi hanya perlu bila password diisi (saat mengubah, password boleh kosong).
            if (tambah || form.password.isNotEmpty()) {
                KolomPassword(
                    value = form.konfirmasiPassword,
                    onValueChange = { viewModel.ubahForm(form.copy(konfirmasiPassword = it)) },
                    label = "Ulangi password",
                    error = uiState.errorKolom(ReviewerAdminViewModel.KOLOM_KONFIRMASI),
                    imeAction = ImeAction.Done,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    uiState.akanDihapus?.let { item ->
        DialogHapusData(
            pesan = "\"${item.nama}\" akan dihapus beserta akun login-nya.",
            sedangMenghapus = uiState.sedangMenyimpan,
            onHapus = viewModel::hapus,
            onBatal = viewModel::batalHapus
        )
    }

    DaftarKelola(
        state = uiState,
        placeholderCari = "Cari nama, NIDN, atau universitas",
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
                "NIDN ${item.nidn} · ${item.universitasSingkatan}",
                "Keahlian: ${item.keahlian} · ${item.email}"
            ),
            onUbah = { viewModel.bukaUbah(item) },
            onHapus = { viewModel.mintaHapus(item) }
        )
    }
}