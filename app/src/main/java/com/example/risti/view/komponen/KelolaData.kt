package com.example.risti.view.komponen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.risti.view.PesanKosong
import com.example.risti.viewmodel.KelolaUiState

/*
 * Komponen bersama halaman kelola data admin (SRS 4.1): kolom cari, daftar, tombol Tambah,
 * bottom sheet form, dialog konfirmasi Hapus data, dan dropdown pilihan.
 * Dipakai tab Data Master (Universitas, Reviewer, Kategori, Jenis Karya) dan menu Pilihan.
 */

/** Pesan daftar kosong dan pencarian tanpa hasil (SRS 4.1), sama untuk semua halaman admin. */
const val PESAN_KOSONG = "Belum ada data. Tekan Tambah untuk mengisi data."
const val PESAN_TIDAK_DITEMUKAN = "Data tidak ditemukan. Coba kata kunci lain."

/**
 * Daftar data beserta kolom cari dan tombol Tambah.
 * Menangani tampilan memuat, gagal memuat, daftar kosong, dan pencarian tanpa hasil.
 */
@Composable
fun <T> DaftarKelola(
    state: KelolaUiState<T, *>,
    placeholderCari: String,
    pesanKosong: String,
    pesanTidakDitemukan: String,
    kunci: (T) -> Any,
    onCari: (String) -> Unit,
    onMuatUlang: () -> Unit,
    onTambah: () -> Unit,
    modifier: Modifier = Modifier,
    keterangan: String? = null,
    kartu: @Composable (T) -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Jarak bawah 88dp agar kartu terakhir tidak tertutup tombol Tambah.
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (keterangan != null) {
                item {
                    Text(
                        text = keterangan,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item {
                OutlinedTextField(
                    value = state.kataKunci,
                    onValueChange = onCari,
                    placeholder = { Text(placeholderCari) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.kataKunci.isNotEmpty()) {
                            IconButton(onClick = { onCari("") }) {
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
                state.sedangMemuat && state.daftar.isEmpty() -> item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) { CircularProgressIndicator() }
                }

                state.pesanError != null -> item {
                    PesanKosong(pesan = state.pesanError.orEmpty(), tombol = "Coba lagi", onTombol = onMuatUlang)
                }

                state.daftar.isEmpty() -> item {
                    PesanKosong(pesan = if (state.kataKunci.isNotBlank()) pesanTidakDitemukan else pesanKosong)
                }

                else -> items(state.daftar, key = kunci) { item -> kartu(item) }
            }
        }

        ExtendedFloatingActionButton(
            onClick = onTambah,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Tambah") },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

/** Kartu satu data: judul, beberapa baris keterangan, serta tombol ubah dan hapus. */
@Composable
fun KartuData(
    judul: String,
    keterangan: List<String>,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 12.dp, end = 4.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                keterangan.forEach { baris ->
                    Text(
                        text = baris,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            TombolUbahHapus(onUbah = onUbah, onHapus = onHapus)
        }
    }
}

/** Ikon ubah dan hapus di kartu data. */
@Composable
fun TombolUbahHapus(onUbah: () -> Unit, onHapus: () -> Unit) {
    IconButton(onClick = onUbah) {
        Icon(Icons.Filled.Edit, contentDescription = "Ubah")
    }
    IconButton(onClick = onHapus) {
        Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
    }
}

/**
 * Bottom sheet form tambah dan ubah (SRS 4.1): judul dan tombol tutup, pesan gagal,
 * isian, lalu tombol Simpan selebar layar (sesuai prototipe).
 * error berisi pesan umum (misalnya penolakan dari server); pesan per kolom tampil di bawah kolomnya.
 * bisaSimpan = false pada form ubah yang belum diubah, sehingga tombol Simpan nonaktif.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetFormData(
    judul: String,
    error: String?,
    sedangMenyimpan: Boolean,
    onSimpan: () -> Unit,
    onBatal: () -> Unit,
    bisaSimpan: Boolean = true,
    isi: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = { if (!sedangMenyimpan) onBatal() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(judul, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onBatal, enabled = !sedangMenyimpan) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup")
                }
            }
            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            isi()
            if (!bisaSimpan) {
                Text(
                    text = "Belum ada perubahan. Ubah data terlebih dahulu untuk menyimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Button(
                onClick = onSimpan,
                enabled = !sedangMenyimpan && bisaSimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                if (sedangMenyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan")
                }
            }
        }
    }
}

/**
 * Kolom teks di form admin. Pesan error tampil di bawah kolom; jika tidak ada error,
 * yang tampil teks bantuan dan penghitung karakter. Isian dipotong sesuai batas Kamus Data.
 */
@Composable
fun KolomForm(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
    modifier: Modifier = Modifier,
    teksBantuan: String? = null,
    maks: Int? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    val keterangan = error ?: listOfNotNull(teksBantuan, maks?.let { "${value.length}/$it" })
        .joinToString(" · ")
        .ifEmpty { null }
    OutlinedTextField(
        value = value,
        onValueChange = { teks -> onValueChange(if (maks != null) teks.take(maks) else teks) },
        label = { Text(label) },
        singleLine = true,
        isError = error != null,
        supportingText = keterangan?.let { { Text(it) } },
        keyboardOptions = keyboardOptions,
        modifier = modifier
    )
}

/** Dialog konfirmasi sebelum menghapus (SRS 4.1, 5.2). */
@Composable
fun DialogHapusData(
    pesan: String,
    sedangMenghapus: Boolean,
    onHapus: () -> Unit,
    onBatal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!sedangMenghapus) onBatal() },
        title = { Text("Hapus data") },
        // Kalimat penutup disamakan dengan dialog hapus karya di Karya Saya.
        text = { Text("$pesan Tindakan ini tidak dapat dibatalkan.") },
        confirmButton = {
            TextButton(
                onClick = onHapus,
                enabled = !sedangMenghapus,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Hapus") }
        },
        dismissButton = {
            TextButton(onClick = onBatal, enabled = !sedangMenghapus) { Text("Batal") }
        }
    )
}

/** Dropdown pilihan di form (pola sama dengan dropdown universitas di Register). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> PilihanDropdown(
    label: String,
    daftar: List<T>,
    terpilih: T?,
    teks: (T) -> String,
    onPilih: (T) -> Unit,
    modifier: Modifier = Modifier,
    pesanKosong: String = "Memuat pilihan...",
    teksBantuan: String? = null,
    error: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { terbuka = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = terpilih?.let(teks) ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            isError = error != null,
            supportingText = (error ?: teksBantuan)?.let { { Text(it) } },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            if (daftar.isEmpty()) {
                DropdownMenuItem(text = { Text(pesanKosong) }, onClick = {}, enabled = false)
            }
            daftar.forEach { pilihan ->
                DropdownMenuItem(
                    text = { Text(teks(pilihan)) },
                    onClick = {
                        onPilih(pilihan)
                        terbuka = false
                    }
                )
            }
        }
    }
}

/** Menampilkan pesanInfo ViewModel di snackbar, lalu menandainya sudah tampil. */
@Composable
fun TampilkanPesan(
    pesan: String?,
    snackbarHostState: SnackbarHostState,
    sudahDitampilkan: () -> Unit
) {
    LaunchedEffect(pesan) {
        pesan?.let {
            snackbarHostState.showSnackbar(it)
            sudahDitampilkan()
        }
    }
}