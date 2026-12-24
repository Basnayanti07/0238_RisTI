package com.example.risti.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Karya
import com.example.risti.ui.theme.DitolakLatar
import com.example.risti.ui.theme.DitolakTeks
import com.example.risti.view.komponen.BadgeStatus
import com.example.risti.view.komponen.IkonJenis
import com.example.risti.view.route.DestinasiKaryaSaya
import com.example.risti.viewmodel.KaryaSayaViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Karya Saya (SRS 3.7): daftar karya milik mahasiswa beserta status (REQ-22),
 * pencarian judul (REQ-29), tombol Unggah dan Ubah yang membuka form di bottom sheet
 * (REQ-23, REQ-27, SRS 4.1), serta Hapus dengan dialog (REQ-28).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKaryaSaya(
    modifier: Modifier = Modifier,
    viewModel: KaryaSayaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat setiap kali halaman tampil, agar status terbaru dari reviewer langsung terlihat.
    LaunchedEffect(Unit) { viewModel.muat() }

    // REQ-23, REQ-27, SRS 4.1: form unggah dan ubah karya sebagai bottom sheet.
    if (uiState.formTerbuka) {
        SheetFormKarya(
            idKarya = uiState.idKaryaDiubah,
            onTutup = viewModel::tutupForm,
            onTersimpan = viewModel::formTersimpan
        )
    }

    LaunchedEffect(uiState.pesanInfo) {
        uiState.pesanInfo?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahDitampilkan()
        }
    }

    // REQ-28: dialog konfirmasi "Hapus data".
    uiState.karyaAkanDihapus?.let { karya ->
        AlertDialog(
            onDismissRequest = { if (!uiState.sedangMenghapus) viewModel.batalHapus() },
            title = { Text("Hapus data") },
            text = { Text("Hapus karya \"${karya.judul}\" beserta file PDF-nya? Tindakan ini tidak dapat dibatalkan.") },
            confirmButton = {
                TextButton(
                    onClick = viewModel::hapus,
                    enabled = !uiState.sedangMenghapus,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalHapus, enabled = !uiState.sedangMenghapus) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(DestinasiKaryaSaya.titleRes)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = viewModel::bukaUnggah,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Unggah") }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            // Ruang bawah ekstra agar kartu terakhir tidak tertutup tombol Unggah.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.kataKunci,
                    onValueChange = viewModel::ubahKataKunci,
                    placeholder = { Text("Cari judul karya saya") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.kataKunci.isNotEmpty()) {
                            IconButton(onClick = { viewModel.ubahKataKunci("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Hapus pencarian")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when {
                uiState.sedangMemuat && uiState.karya.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                }

                uiState.pesanError != null -> item {
                    PesanKosong(
                        pesan = uiState.pesanError.orEmpty(),
                        tombol = "Coba lagi",
                        onTombol = viewModel::muat
                    )
                }

                uiState.karya.isEmpty() -> item {
                    PesanKosong(
                        pesan = if (uiState.kataKunci.isNotBlank()) "Karya tidak ditemukan"
                        else "Belum ada karya. Tekan Unggah untuk menambahkan karya pertama."
                    )
                }

                else -> items(uiState.karya, key = { it.id }) { karya ->
                    KartuKaryaSaya(
                        karya = karya,
                        onUbah = { viewModel.bukaUbah(karya) },
                        onHapus = { viewModel.mintaHapus(karya) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KartuKaryaSaya(
    karya: Karya,
    onUbah: () -> Unit,
    onHapus: () -> Unit
) {
    // SRS 3.6.1: Detail dibuka dari Beranda, banner, Koleksi, atau Riwayat, jadi kartu ini tidak
    // dapat ditekan. Karya sendiri dikelola lewat tombol Ubah dan Hapus.
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // SRS 4.1: ikon sesuai jenis karya.
                IkonJenis(karya.jenis, Modifier.padding(end = 12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    BadgeStatus(karya.status)
                    Text(
                        text = karya.judul,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${karya.jenis} · ${karya.kategori} · ${karya.tahun}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onUbah) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah")
                }
                IconButton(onClick = onHapus) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            // REQ-22: alasan penolakan sebagai catatan reviewer, tanpa identitas reviewer.
            if (karya.status == "Ditolak" && !karya.alasanPenolakan.isNullOrBlank()) {
                Text(
                    text = "Catatan reviewer: ${karya.alasanPenolakan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DitolakTeks,
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .fillMaxWidth()
                        .background(DitolakLatar, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }
        }
    }
}