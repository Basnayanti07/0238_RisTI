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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Karya
import com.example.risti.ui.theme.DitolakLatar
import com.example.risti.ui.theme.DitolakTeks
import com.example.risti.view.komponen.BadgeStatus
import com.example.risti.view.komponen.IkonJenis
import com.example.risti.view.komponen.LabelKecil
import com.example.risti.view.route.DestinasiReview
import com.example.risti.viewmodel.DAFTAR_STATUS_REVIEW
import com.example.risti.viewmodel.MIN_ALASAN_TOLAK
import com.example.risti.viewmodel.ReviewViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Halaman Review (SRS 3.10): karya yang ditugaskan kepada reviewer tanpa nama dan NIM penulis,
 * dikelompokkan per status beserta jumlahnya, dapat dicari, diperiksa PDF-nya, lalu disetujui
 * atau ditolak. Tombol Keluar reviewer berada di halaman ini.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanReview(
    keLihatPdf: (idKarya: Int) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReviewViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    // REQ-40: bottom sheet Alasan penolakan.
    uiState.karyaDitolak?.let { karya ->
        SheetAlasanTolak(
            karya = karya,
            alasan = uiState.alasan,
            error = uiState.errorAlasan,
            sedangMengirim = uiState.sedangMengirim == karya.id,
            onUbah = viewModel::ubahAlasan,
            onKirim = viewModel::kirimTolak,
            onBatal = viewModel::batalTolak
        )
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DestinasiReview.titleRes)) },
                actions = {
                    TextButton(
                        onClick = onKeluar,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Text("Keluar", modifier = Modifier.padding(start = 6.dp))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // REQ-37: kelompok status beserta jumlahnya.
            val indeksTab = DAFTAR_STATUS_REVIEW.indexOf(uiState.statusDipilih).coerceAtLeast(0)
            PrimaryTabRow(selectedTabIndex = indeksTab) {
                DAFTAR_STATUS_REVIEW.forEachIndexed { i, status ->
                    Tab(
                        selected = i == indeksTab,
                        onClick = { viewModel.pilihStatus(status) },
                        text = { Text("$status (${uiState.jumlah[status] ?: 0})") }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = uiState.kataKunci,
                        onValueChange = viewModel::ubahKataKunci,
                        placeholder = { Text("Cari judul karya") },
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
                            else "Tidak ada karya berstatus ${uiState.statusDipilih}"
                        )
                    }

                    else -> items(uiState.karya, key = { it.id }) { karya ->
                        KartuReview(
                            karya = karya,
                            sedangMengirim = uiState.sedangMengirim == karya.id,
                            onLihatPdf = { keLihatPdf(karya.id) },
                            onSetujui = { viewModel.setujui(karya) },
                            onTolak = { viewModel.mulaiTolak(karya) }
                        )
                    }
                }
            }
        }
    }
}

/** Kartu karya review: tanpa nama, NIM, dan universitas penulis (BR-13). */
@Composable
private fun KartuReview(
    karya: Karya,
    sedangMengirim: Boolean,
    onLihatPdf: () -> Unit,
    onSetujui: () -> Unit,
    onTolak: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BadgeStatus(karya.status)
                LabelKecil(karya.jenis)
                LabelKecil(karya.kategori)
            }
            // SRS 4.1: ikon sesuai jenis karya; nama penulis tetap tidak ditampilkan (BR-13).
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IkonJenis(karya.jenis)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = karya.judul,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Tahun ${karya.tahun}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Text(
                text = karya.abstrak,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            if (karya.status == "Ditolak" && !karya.alasanPenolakan.isNullOrBlank()) {
                Text(
                    text = "Alasan penolakan: ${karya.alasanPenolakan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = DitolakTeks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DitolakLatar, RoundedCornerShape(8.dp))
                        .padding(10.dp)
                )
            }

            // REQ-38: periksa PDF di dalam aplikasi sebelum memutuskan.
            OutlinedButton(onClick = onLihatPdf, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.PictureAsPdf, contentDescription = null)
                Text("Lihat PDF", modifier = Modifier.padding(start = 8.dp))
            }

            // Keputusan hanya untuk karya yang masih Menunggu.
            if (karya.status == "Menunggu") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onTolak,
                        enabled = !sedangMengirim,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.weight(1f)
                    ) { Text("Tolak") }
                    Button(
                        onClick = onSetujui,
                        enabled = !sedangMengirim,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (sedangMengirim) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Text("Setujui")
                        }
                    }
                }
            }
        }
    }
}

/** REQ-40: bottom sheet Alasan penolakan, minimal 10 karakter. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SheetAlasanTolak(
    karya: Karya,
    alasan: String,
    error: String?,
    sedangMengirim: Boolean,
    onUbah: (String) -> Unit,
    onKirim: () -> Unit,
    onBatal: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { if (!sedangMengirim) onBatal() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Alasan penolakan", style = MaterialTheme.typography.titleLarge)
            Text(
                text = karya.judul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = alasan,
                onValueChange = onUbah,
                label = { Text("Catatan untuk penulis") },
                minLines = 3,
                isError = error != null,
                supportingText = {
                    Text(error ?: "${alasan.trim().length}/$MIN_ALASAN_TOLAK karakter minimal")
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
            ) {
                TextButton(onClick = onBatal, enabled = !sedangMengirim) { Text("Batal") }
                Button(
                    onClick = onKirim,
                    enabled = !sedangMengirim,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    if (sedangMengirim) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Tolak karya")
                    }
                }
            }
        }
    }
}