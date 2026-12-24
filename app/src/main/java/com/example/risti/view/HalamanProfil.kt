package com.example.risti.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.local.EntriRiwayat
import com.example.risti.ui.theme.HijauMuda
import com.example.risti.ui.theme.HijauTua
import com.example.risti.view.komponen.labelAsal
import com.example.risti.view.route.DestinasiProfil
import com.example.risti.viewmodel.ProfilViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Profil mahasiswa (SRS 3.9): data akun (REQ-34), lima riwayat bacaan terakhir dari file
 * riwayat.json (REQ-35), tombol Bersihkan riwayat (REQ-36), dan tombol Keluar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanProfil(
    keDetail: (idKarya: Int) -> Unit,
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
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

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(DestinasiProfil.titleRes)) }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val sesi = uiState.sesi

            // REQ-34: nama, NIM, universitas, email, dan peran.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(HijauMuda, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = sesi?.nama?.firstOrNull()?.uppercase() ?: "",
                                style = MaterialTheme.typography.headlineSmall,
                                color = HijauTua,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(modifier = Modifier.padding(start = 16.dp)) {
                            Text(sesi?.nama.orEmpty(), style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = sesi?.role.orEmpty().replaceFirstChar { it.uppercase() },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider()
                    BarisInfo("NIM", sesi?.nim ?: "-")
                    BarisInfo("Universitas", sesi?.universitas ?: "-")
                    BarisInfo("Email", sesi?.email.orEmpty())
                    BarisInfo("Peran", sesi?.role.orEmpty().replaceFirstChar { it.uppercase() })
                }
            }

            // REQ-35, REQ-36: riwayat bacaan.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Riwayat bacaan",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = viewModel::bersihkanRiwayat,
                    enabled = uiState.riwayat.isNotEmpty()
                ) { Text("Bersihkan riwayat") }
            }

            if (uiState.riwayat.isEmpty()) {
                Text(
                    text = "Belum ada karya yang dibuka.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    uiState.riwayat.forEachIndexed { i, entri ->
                        if (i > 0) HorizontalDivider()
                        BarisRiwayat(entri = entri, onKlik = { keDetail(entri.idKarya) })
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            OutlinedButton(
                onClick = onKeluar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Text(text = "Keluar", modifier = Modifier.padding(start = 8.dp))
            }
        }
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
    Row {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.35f)
        )
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.65f))
    }
}

/** Satu riwayat; ditekan untuk membuka detail karya (REQ-35). */
@Composable
private fun BarisRiwayat(entri: EntriRiwayat, onKlik: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onKlik)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(
                text = entri.judul,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${entri.penulis} · ${labelAsal(entri.universitas)} · ${entri.tahun}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}