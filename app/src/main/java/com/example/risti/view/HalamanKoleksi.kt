package com.example.risti.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Koleksi
import com.example.risti.ui.theme.HijauMuda
import com.example.risti.ui.theme.HijauTua
import com.example.risti.view.komponen.IkonJenis
import com.example.risti.view.komponen.labelAsal
import com.example.risti.view.route.DestinasiKoleksi
import com.example.risti.viewmodel.KoleksiViewModel
import com.example.risti.viewmodel.MAKS_CATATAN
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Koleksi mahasiswa (SRS 3.8): daftar karya tersimpan beserta catatan pribadi (REQ-31),
 * ubah catatan lewat bottom sheet dan hapus setelah konfirmasi (REQ-32), serta cari judul (REQ-33).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanKoleksi(
    keDetail: (idKarya: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KoleksiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.muat() }

    LaunchedEffect(uiState.pesanInfo) {
        uiState.pesanInfo?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahDitampilkan()
        }
    }

    // REQ-32: bottom sheet catatan.
    uiState.koleksiDiedit?.let { item ->
        SheetCatatan(
            judul = item.judul,
            catatan = uiState.teksCatatan,
            error = uiState.errorCatatan,
            bisaSimpan = uiState.catatanBerubah,
            sedangMenyimpan = uiState.sedangMenyimpan,
            onUbah = viewModel::ubahTeksCatatan,
            onSimpan = viewModel::simpanCatatan,
            onBatal = viewModel::batalUbahCatatan
        )
    }

    // REQ-32: konfirmasi sebelum menghapus.
    uiState.koleksiAkanDihapus?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!uiState.sedangMenyimpan) viewModel.batalHapus() },
            title = { Text("Hapus data") },
            text = { Text("Hapus \"${item.judul}\" dari koleksi? Catatan pribadinya ikut terhapus.") },
            confirmButton = {
                TextButton(
                    onClick = viewModel::hapus,
                    enabled = !uiState.sedangMenyimpan,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalHapus, enabled = !uiState.sedangMenyimpan) {
                    Text("Batal")
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(DestinasiKoleksi.titleRes)) }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = uiState.kataKunci,
                    onValueChange = viewModel::ubahKataKunci,
                    placeholder = { Text("Cari judul di koleksi") },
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
                uiState.sedangMemuat && uiState.koleksi.isEmpty() -> item {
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

                uiState.koleksi.isEmpty() -> item {
                    PesanKosong(
                        pesan = if (uiState.kataKunci.isNotBlank()) "Karya tidak ditemukan di koleksi"
                        else "Koleksi masih kosong. Simpan karya dari halaman Detail."
                    )
                }

                else -> items(uiState.koleksi, key = { it.id }) { item ->
                    KartuKoleksi(
                        item = item,
                        onKlik = { keDetail(item.karyaId) },
                        onUbahCatatan = { viewModel.mulaiUbahCatatan(item) },
                        onHapus = { viewModel.mintaHapus(item) }
                    )
                }
            }
        }
    }
}

/** REQ-31: judul, penulis, universitas, tahun, dan catatan pribadi; ditekan untuk membuka detail. */
@Composable
private fun KartuKoleksi(
    item: Koleksi,
    onKlik: () -> Unit,
    onUbahCatatan: () -> Unit,
    onHapus: () -> Unit
) {
    Card(
        onClick = onKlik,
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
                IkonJenis(item.jenis, Modifier.padding(end = 12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = item.judul,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${item.penulis} · ${labelAsal(item.universitas)} · ${item.tahun}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onUbahCatatan) {
                    Icon(Icons.Filled.EditNote, contentDescription = "Ubah catatan")
                }
                IconButton(onClick = onHapus) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Hapus dari koleksi",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Text(
                text = item.catatan.ifBlank { "Belum ada catatan" },
                style = MaterialTheme.typography.bodySmall,
                fontStyle = if (item.catatan.isBlank()) FontStyle.Italic else FontStyle.Normal,
                color = if (item.catatan.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else HijauTua,
                modifier = Modifier
                    .padding(end = 12.dp)
                    .fillMaxWidth()
                    .background(HijauMuda.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                    .padding(10.dp)
            )
        }
    }
}

/** REQ-32: bottom sheet untuk mengubah catatan pribadi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetCatatan(
    judul: String,
    catatan: String,
    error: String?,
    bisaSimpan: Boolean,
    sedangMenyimpan: Boolean,
    onUbah: (String) -> Unit,
    onSimpan: () -> Unit,
    onBatal: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { if (!sedangMenyimpan) onBatal() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Catatan pribadi", style = MaterialTheme.typography.titleLarge)
            Text(
                text = judul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = catatan,
                onValueChange = onUbah,
                label = { Text("Catatan") },
                placeholder = { Text("Misalnya: referensi untuk bab 2") },
                minLines = 4,
                isError = error != null,
                supportingText = { Text(error ?: "${catatan.length}/$MAKS_CATATAN") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                TextButton(onClick = onBatal, enabled = !sedangMenyimpan) { Text("Batal") }
                // Simpan nonaktif selama catatan belum diubah, termasuk catatan kosong yang tetap kosong.
                Button(onClick = onSimpan, enabled = !sedangMenyimpan && bisaSimpan) {
                    if (sedangMenyimpan) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Simpan")
                    }
                }
            }
        }
    }
}