package com.example.risti.view

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.R
import com.example.risti.modeldata.Referensi
import com.example.risti.ui.theme.MenungguLatar
import com.example.risti.ui.theme.MenungguTeks
import com.example.risti.viewmodel.FormKaryaViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Form unggah dan ubah karya (REQ-23, REQ-27): judul, abstrak, tahun, kategori, jenis karya,
 * dan file PDF. Reviewer tidak dipilih di sini karena ditentukan server (BR-12).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanFormKarya(
    kembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormKaryaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // REQ-23: pemilih file hanya menampilkan dokumen PDF.
    val pemilihPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val (nama, ukuran) = infoBerkas(context, uri)
            viewModel.pilihBerkas(uri, nama, ukuran)
        }
    }

    // Berhasil: Toast tetap terlihat setelah halaman kembali ke Karya Saya.
    LaunchedEffect(uiState.pesanBerhasil) {
        uiState.pesanBerhasil?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            kembali()
        }
    }
    LaunchedEffect(uiState.pesanError) {
        uiState.pesanError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahDitampilkan()
        }
    }

    val judulHalaman = if (uiState.modeUbah) R.string.judul_ubah_karya else R.string.judul_unggah_karya

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(judulHalaman)) },
                navigationIcon = {
                    IconButton(onClick = kembali) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.sedangMemuat) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = uiState.judul,
                onValueChange = viewModel::ubahJudul,
                label = { Text("Judul") },
                isError = uiState.errorJudul != null,
                supportingText = { uiState.errorJudul?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.abstrak,
                onValueChange = viewModel::ubahAbstrak,
                label = { Text("Abstrak") },
                minLines = 4,
                isError = uiState.errorAbstrak != null,
                supportingText = { uiState.errorAbstrak?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.tahun,
                onValueChange = viewModel::ubahTahun,
                label = { Text("Tahun") },
                singleLine = true,
                isError = uiState.errorTahun != null,
                supportingText = { uiState.errorTahun?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            PilihanReferensi(
                label = "Kategori",
                daftar = uiState.daftarKategori,
                terpilih = uiState.kategori,
                error = uiState.errorKategori,
                onPilih = viewModel::pilihKategori
            )

            PilihanReferensi(
                label = "Jenis karya",
                daftar = uiState.daftarJenis,
                terpilih = uiState.jenis,
                error = uiState.errorJenis,
                onPilih = viewModel::pilihJenis
            )

            // REQ-23, BR-14: pengingat agar review tetap anonim.
            Text(
                text = "Jangan mencantumkan nama dan NIM di dalam file PDF agar review tetap anonim.",
                style = MaterialTheme.typography.bodySmall,
                color = MenungguTeks,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MenungguLatar, RoundedCornerShape(8.dp))
                    .padding(12.dp)
            )

            OutlinedButton(
                onClick = { pemilihPdf.launch(arrayOf("application/pdf")) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Icon(Icons.Filled.AttachFile, contentDescription = null)
                Text(
                    text = uiState.namaBerkas ?: "Pilih file PDF (maks. 10 MB)",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            val keteranganBerkas = uiState.errorBerkas
                ?: if (uiState.modeUbah && uiState.berkas == null) "Kosongkan jika tidak mengganti file PDF" else null
            keteranganBerkas?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (uiState.errorBerkas != null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Button(
                onClick = viewModel::simpan,
                enabled = !uiState.sedangMenyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
                    .height(48.dp)
            ) {
                if (uiState.sedangMenyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (uiState.modeUbah) "Simpan perubahan" else "Unggah")
                }
            }
        }
    }
}

/** Dropdown kategori atau jenis karya, mengikuti pola dropdown universitas di Register. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihanReferensi(
    label: String,
    daftar: List<Referensi>,
    terpilih: Referensi?,
    error: String?,
    onPilih: (Referensi) -> Unit
) {
    var terbuka by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(expanded = terbuka, onExpandedChange = { terbuka = it }) {
        OutlinedTextField(
            value = terpilih?.nama ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            daftar.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item.nama) },
                    onClick = {
                        onPilih(item)
                        terbuka = false
                    }
                )
            }
        }
    }
}

/** Membaca nama file dan ukurannya (byte) dari PDF yang dipilih. */
private fun infoBerkas(context: Context, uri: Uri): Pair<String, Long> {
    var nama = "berkas.pdf"
    var ukuran = 0L
    context.contentResolver.query(uri, null, null, null, null)?.use { kursor ->
        if (kursor.moveToFirst()) {
            val iNama = kursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            val iUkuran = kursor.getColumnIndex(OpenableColumns.SIZE)
            if (iNama >= 0) nama = kursor.getString(iNama) ?: nama
            if (iUkuran >= 0 && !kursor.isNull(iUkuran)) ukuran = kursor.getLong(iUkuran)
        }
    }
    return nama to ukuran
}