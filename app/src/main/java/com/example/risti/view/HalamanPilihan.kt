package com.example.risti.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.ui.theme.DaftarWarnaBanner
import com.example.risti.ui.theme.MenungguLatar
import com.example.risti.ui.theme.MenungguTeks
import com.example.risti.ui.theme.warnaBannerDariHex
import com.example.risti.view.komponen.DaftarKelola
import com.example.risti.view.komponen.DialogHapusData
import com.example.risti.view.komponen.KolomForm
import com.example.risti.view.komponen.PESAN_TIDAK_DITEMUKAN
import com.example.risti.view.komponen.PilihanDropdown
import com.example.risti.view.komponen.SheetFormData
import com.example.risti.view.komponen.TampilkanPesan
import com.example.risti.view.komponen.TombolUbahHapus
import com.example.risti.view.komponen.labelAsal
import com.example.risti.viewmodel.KaryaPilihanAdminViewModel
import com.example.risti.viewmodel.Validasi
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Menu Pilihan admin (SRS 3.16): banner karya pilihan di Beranda.
 * Tambah dan ubah karya Disetujui, label, dan warna dari lima warna tetap (REQ-61, REQ-62),
 * hapus setelah konfirmasi (REQ-63), serta cari berdasarkan label atau judul (REQ-64).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPilihan(
    modifier: Modifier = Modifier,
    viewModel: KaryaPilihanAdminViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val karyaDisetujui by viewModel.karyaDisetujui.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.muat() }
    TampilkanPesan(uiState.pesanInfo, snackbarHostState, viewModel::pesanSudahDitampilkan)

    uiState.form?.let { form ->
        // REQ-62: hanya karya Disetujui yang belum menjadi karya pilihan.
        val pilihanKarya = viewModel.pilihanKarya(
            karyaDisetujui = karyaDisetujui,
            karyaSaatIni = if (uiState.idDiubah != null) form.karyaId else null
        )
        SheetFormData(
            judul = if (uiState.idDiubah == null) "Tambah karya pilihan" else "Ubah karya pilihan",
            error = uiState.errorUmum,
            sedangMenyimpan = uiState.sedangMenyimpan,
            onSimpan = viewModel::simpan,
            onBatal = viewModel::tutupForm,
            bisaSimpan = uiState.adaPerubahan
        ) {
            PilihanDropdown(
                label = "Karya (hanya yang Disetujui)",
                daftar = pilihanKarya,
                terpilih = karyaDisetujui.firstOrNull { it.id == form.karyaId },
                teks = { it.judul },
                onPilih = { viewModel.ubahForm(form.copy(karyaId = it.id)) },
                pesanKosong = "Semua karya Disetujui sudah menjadi pilihan",
                error = uiState.errorKolom(KaryaPilihanAdminViewModel.KOLOM_KARYA),
                modifier = Modifier.fillMaxWidth()
            )
            KolomForm(
                value = form.label,
                onValueChange = { viewModel.ubahForm(form.copy(label = it)) },
                label = "Label banner",
                error = uiState.errorKolom(KaryaPilihanAdminViewModel.KOLOM_LABEL),
                teksBantuan = "Contoh Inspiratif",
                maks = Validasi.MAKS_LABEL,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Warna banner", style = MaterialTheme.typography.labelLarge)
            PilihanWarna(
                terpilih = form.warna,
                onPilih = { viewModel.ubahForm(form.copy(warna = it)) }
            )
        }
    }

    uiState.akanDihapus?.let { item ->
        DialogHapusData(
            pesan = "\"${item.label}\" akan dihapus.",
            sedangMenghapus = uiState.sedangMenyimpan,
            onHapus = viewModel::hapus,
            onBatal = viewModel::batalHapus
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("Karya Pilihan") }) }
    ) { innerPadding ->
        DaftarKelola(
            state = uiState,
            placeholderCari = "Cari label atau judul",
            pesanKosong = "Belum ada karya pilihan. Tekan Tambah untuk membuat banner.",
            pesanTidakDitemukan = PESAN_TIDAK_DITEMUKAN,
            kunci = { it.id },
            onCari = viewModel::ubahKataKunci,
            onMuatUlang = viewModel::muat,
            onTambah = viewModel::bukaTambah,
            keterangan = "Banner yang tampil di Beranda mahasiswa dan reviewer.",
            modifier = Modifier.padding(innerPadding)
        ) { item ->
            KartuPilihan(
                item = item,
                onUbah = { viewModel.bukaUbah(item) },
                onHapus = { viewModel.mintaHapus(item) }
            )
        }
    }
}

/** Kartu karya pilihan: pratinjau banner seperti di Beranda, nama warna, serta ubah dan hapus. */
@Composable
private fun KartuPilihan(item: KaryaPilihan, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(start = 12.dp, top = 12.dp, end = 4.dp, bottom = 4.dp)) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = warnaBannerDariHex(item.warna))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                    Text(
                        text = item.judul,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.penulis} · ${labelAsal(item.universitas)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            // Admin melihat semua banner; yang karyanya belum Disetujui tidak tampil di Beranda (BR-03).
            if (item.status != "Disetujui") {
                Text(
                    text = "Tidak tampil di Beranda: karya sedang berstatus ${item.status}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MenungguTeks,
                    modifier = Modifier
                        .padding(top = 8.dp, end = 8.dp)
                        .fillMaxWidth()
                        .background(MenungguLatar, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Warna: ${namaWarna(item.warna)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                TombolUbahHapus(onUbah = onUbah, onHapus = onHapus)
            }
        }
    }
}

private fun namaWarna(hex: String): String =
    DaftarWarnaBanner.firstOrNull { it.hex.equals(hex, ignoreCase = true) }?.nama ?: hex

/** REQ-61, BR-08: lima warna tetap; warna terpilih diberi lingkaran tepi. */
@Composable
private fun PilihanWarna(terpilih: String, onPilih: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DaftarWarnaBanner.forEach { pilihan ->
            val dipilih = pilihan.hex.equals(terpilih, ignoreCase = true)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.clickable { onPilih(pilihan.hex) }
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .border(
                            width = 3.dp,
                            color = if (dipilih) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                            shape = CircleShape
                        )
                        .padding(5.dp)
                        .background(pilihan.warna, CircleShape)
                )
                Text(
                    text = pilihan.nama,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}