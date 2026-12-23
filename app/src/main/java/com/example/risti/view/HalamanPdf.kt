package com.example.risti.view

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.view.route.DestinasiPdf
import com.example.risti.viewmodel.PdfViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/** REQ-38: pembaca berkas PDF karya di dalam aplikasi untuk reviewer. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPdf(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PdfViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DestinasiPdf.titleRes)) },
                navigationIcon = {
                    IconButton(onClick = kembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.sedangMemuat -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            uiState.pesanError != null -> PesanKosong(
                pesan = uiState.pesanError.orEmpty(),
                tombol = "Coba lagi",
                onTombol = viewModel::muat,
                modifier = Modifier.padding(innerPadding)
            )

            else -> BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                // Lebar gambar = lebar layar dikurangi jarak tepi, dalam piksel.
                val lebarPx = with(LocalDensity.current) { (maxWidth - 16.dp).roundToPx() }
                LazyColumn(
                    contentPadding = PaddingValues(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(count = uiState.jumlahHalaman) { indeks ->
                        HalamanGambar(
                            gambarHalaman = { viewModel.gambarHalaman(indeks, lebarPx) },
                            nomor = indeks + 1,
                            total = uiState.jumlahHalaman
                        )
                    }
                }
            }
        }
    }
}

/** Satu halaman PDF; digambar saat pertama kali tampil di layar. */
@Composable
private fun HalamanGambar(
    gambarHalaman: suspend () -> Bitmap?,
    nomor: Int,
    total: Int
) {
    val gambar by produceState<Bitmap?>(initialValue = null, nomor) {
        value = gambarHalaman()
    }

    val bitmap = gambar
    if (bitmap == null) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) { CircularProgressIndicator() }
    } else {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Halaman $nomor dari $total",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    }
}