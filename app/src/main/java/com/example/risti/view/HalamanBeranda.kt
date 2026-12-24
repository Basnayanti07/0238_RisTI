package com.example.risti.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.ui.theme.warnaBannerDariHex
import com.example.risti.view.komponen.KartuKarya
import com.example.risti.view.komponen.labelAsal
import com.example.risti.viewmodel.BerandaViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Beranda mahasiswa dan reviewer (SRS 3.5):
 * sapaan, banner karya pilihan, kolom cari, tiga dropdown filter, dan daftar karya Disetujui.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanBeranda(
    keDetail: (idKarya: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BerandaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    // REQ-12: sapaan nama pengguna.
                    Column {
                        Text("Halo, ${uiState.nama}", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Temukan referensi riset Teknologi Informasi",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::muatUlang) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // REQ-13: kolom cari judul atau penulis.
            item {
                OutlinedTextField(
                    value = uiState.kataKunci,
                    onValueChange = viewModel::ubahKataKunci,
                    placeholder = { Text("Cari judul atau penulis") },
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

            // REQ-13: dropdown filter universitas, jenis karya, dan kategori.
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownFilter(
                        label = "Universitas",
                        terpilih = uiState.universitasDipilih?.let { it.singkatan ?: it.nama },
                        pilihan = uiState.daftarUniversitas,
                        teksPilihan = { it.singkatan ?: it.nama },
                        onPilih = viewModel::pilihUniversitas
                    )
                    DropdownFilter(
                        label = "Jenis karya",
                        terpilih = uiState.jenisDipilih?.nama,
                        pilihan = uiState.daftarJenis,
                        teksPilihan = { it.nama },
                        onPilih = viewModel::pilihJenis
                    )
                    DropdownFilter(
                        label = "Kategori",
                        terpilih = uiState.kategoriDipilih?.nama,
                        pilihan = uiState.daftarKategori,
                        teksPilihan = { it.nama },
                        onPilih = viewModel::pilihKategori
                    )
                }
            }

            // REQ-12: banner karya pilihan; disembunyikan saat mencari agar hasil langsung terlihat.
            if (!uiState.sedangMencari && uiState.banner.isNotEmpty()) {
                item { BannerPilihan(daftar = uiState.banner, onKlik = keDetail) }
            }

            // REQ-13: jumlah hasil.
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.sedangMencari) "Hasil pencarian" else "Karya terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    if (!uiState.sedangMemuat && uiState.pesanError == null) {
                        Text(
                            text = "${uiState.karya.size} karya",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            when {
                uiState.sedangMemuat -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                }

                // SRS 5.1: server mati tidak membuat aplikasi crash, melainkan menampilkan pesan.
                uiState.pesanError != null -> item {
                    PesanKosong(
                        pesan = uiState.pesanError.orEmpty(),
                        tombol = "Coba lagi",
                        onTombol = viewModel::muatUlang
                    )
                }

                // REQ-16
                uiState.karya.isEmpty() -> item {
                    PesanKosong(
                        pesan = if (uiState.sedangMencari) "Karya tidak ditemukan"
                        else "Belum ada karya yang disetujui"
                    )
                }

                else -> items(uiState.karya, key = { it.id }) { karya ->
                    KartuKarya(karya = karya, onClick = { keDetail(karya.id) })
                }
            }
        }
    }
}

/** Tombol filter yang membuka dropdown. Pilihan "Semua" menghapus filter. */
@Composable
private fun <T> DropdownFilter(
    label: String,
    terpilih: String?,
    pilihan: List<T>,
    teksPilihan: (T) -> String,
    onPilih: (T?) -> Unit
) {
    var terbuka by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = terpilih != null,
            onClick = { terbuka = true },
            label = { Text(terpilih ?: label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) }
        )
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            DropdownMenuItem(
                text = { Text("Semua") },
                onClick = {
                    onPilih(null)
                    terbuka = false
                }
            )
            pilihan.forEach { item ->
                DropdownMenuItem(
                    text = { Text(teksPilihan(item)) },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    }
                )
            }
        }
    }
}

/** REQ-12: banner geser berisi label, judul, dan warna dari admin. */
@Composable
private fun BannerPilihan(daftar: List<KaryaPilihan>, onKlik: (Int) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(daftar, key = { it.id }) { pilihan ->
            Card(
                onClick = { onKlik(pilihan.karyaId) },
                modifier = Modifier.width(280.dp),
                colors = CardDefaults.cardColors(containerColor = warnaBannerDariHex(pilihan.warna))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pilihan.label.uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Text(
                        text = pilihan.judul,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pilihan.penulis} · ${labelAsal(pilihan.universitas)} · ${pilihan.tahun}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

/** Pesan di tengah daftar untuk data kosong atau error, dengan tombol opsional. */
@Composable
fun PesanKosong(
    pesan: String,
    modifier: Modifier = Modifier,
    tombol: String? = null,
    onTombol: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (tombol != null) {
            OutlinedButton(onClick = onTombol) { Text(tombol) }
        }
    }
}