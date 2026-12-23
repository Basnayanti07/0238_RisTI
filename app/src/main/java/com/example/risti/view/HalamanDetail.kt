package com.example.risti.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Karya
import com.example.risti.view.komponen.LabelKecil
import com.example.risti.view.route.DestinasiDetail
import com.example.risti.viewmodel.DetailViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Detail karya (SRS 3.6): judul, penulis, universitas, tahun, jenis, kategori, dan abstrak
 * tanpa identitas reviewer (REQ-17), serta tombol Unduh PDF (REQ-19).
 * Tombol Simpan ke koleksi (REQ-20) ditambahkan bersama fitur Koleksi.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDetail(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.pesanInfo) {
        uiState.pesanInfo?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DestinasiDetail.titleRes)) },
                navigationIcon = {
                    // REQ-21: kembali ke halaman asal.
                    IconButton(onClick = kembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        val karya = uiState.karya
        when {
            uiState.sedangMemuat -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            uiState.pesanError != null || karya == null -> PesanKosong(
                pesan = uiState.pesanError ?: "Karya tidak ditemukan",
                tombol = "Coba lagi",
                onTombol = viewModel::muat,
                modifier = Modifier.padding(innerPadding)
            )

            else -> IsiDetail(
                karya = karya,
                sedangMengunduh = uiState.sedangMengunduh,
                onUnduh = viewModel::unduhPdf,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun IsiDetail(
    karya: Karya,
    sedangMengunduh: Boolean,
    onUnduh: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LabelKecil(karya.jenis)
            LabelKecil(karya.kategori)
        }

        Text(text = karya.judul, style = MaterialTheme.typography.headlineSmall)

        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = karya.penulis.orEmpty(),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "${karya.universitas.orEmpty()} · ${karya.tahun}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        HorizontalDivider()

        Text(text = "Abstrak", style = MaterialTheme.typography.titleMedium)
        Text(text = karya.abstrak, style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = onUnduh,
            enabled = !sedangMengunduh,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            if (sedangMengunduh) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Filled.Download, contentDescription = null)
                Text("Unduh PDF", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}
