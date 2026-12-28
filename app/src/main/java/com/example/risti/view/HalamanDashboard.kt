package com.example.risti.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Statistik
import com.example.risti.ui.theme.HijauUmy
import com.example.risti.ui.theme.MerahError
import com.example.risti.view.route.DestinasiDashboard
import com.example.risti.viewmodel.DashboardViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/** Warna batang per status, sama dengan prototipe. */
private val WarnaMenunggu = Color(0xFFD69A06)
private val DAFTAR_STATUS = listOf("Menunggu", "Disetujui", "Ditolak")

/**
 * Dashboard admin (SRS 3.11): ringkasan jumlah universitas, reviewer, mahasiswa, dan karya
 * per status (REQ-42) yang dimuat ulang setiap kali halaman dibuka (REQ-43).
 * Admin tidak mereview karya. Tombol Keluar admin berada di halaman ini.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDashboard(
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    // REQ-43: LaunchedEffect(Unit) berjalan lagi setiap halaman ini dibuka dari menu bawah.
    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(DestinasiDashboard.titleRes)) },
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
        val statistik = uiState.statistik
        when {
            uiState.sedangMemuat && statistik == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            uiState.pesanError != null && statistik == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                PesanKosong(
                    pesan = uiState.pesanError.orEmpty(),
                    tombol = "Coba lagi",
                    onTombol = viewModel::muat
                )
            }

            statistik != null -> IsiDashboard(
                namaAdmin = uiState.namaAdmin,
                statistik = statistik,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }
}

@Composable
private fun IsiDashboard(namaAdmin: String, statistik: Statistik, modifier: Modifier = Modifier) {
    val totalKarya = DAFTAR_STATUS.sumOf { statistik.karya[it] ?: 0 }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column {
            Text(
                text = "Masuk sebagai",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(text = namaAdmin, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        // REQ-42: jumlah universitas, reviewer, dan mahasiswa.
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KotakAngka("Universitas", statistik.universitas, Modifier.weight(1f))
            KotakAngka("Reviewer", statistik.reviewer, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KotakAngka("Mahasiswa", statistik.mahasiswa, Modifier.weight(1f))
            KotakAngka("Total karya", totalKarya, Modifier.weight(1f))
        }

        // REQ-42: jumlah karya per status, dengan batang sebanding terhadap total.
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Karya per status", style = MaterialTheme.typography.titleMedium)
                DAFTAR_STATUS.forEach { status ->
                    val jumlah = statistik.karya[status] ?: 0
                    BatangStatus(
                        status = status,
                        jumlah = jumlah,
                        porsi = if (totalKarya == 0) 0f else jumlah.toFloat() / totalKarya,
                        warna = when (status) {
                            "Disetujui" -> HijauUmy
                            "Ditolak" -> MerahError
                            else -> WarnaMenunggu
                        }
                    )
                }
            }
        }
    }
}

/** Kotak ringkasan: keterangan di atas, angka besar di bawah. */
@Composable
private fun KotakAngka(judul: String, jumlah: Int, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = judul,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = jumlah.toString(),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Satu baris status: nama dan jumlah, lalu batang berwarna. */
@Composable
private fun BatangStatus(status: String, jumlah: Int, porsi: Float, warna: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(status, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text(jumlah.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { porsi },
            color = warna,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            drawStopIndicator = {},
            gapSize = 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}