package com.example.risti.view

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.risti.viewmodel.Validasi
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Form unggah dan ubah karya (REQ-23, REQ-27) sebagai bottom sheet di halaman Karya Saya (SRS 4.1):
 * judul, abstrak, tahun, kategori, jenis karya, dan file PDF.
 * Reviewer tidak dipilih di sini karena ditentukan server (BR-12).
 *
 * idKarya null berarti unggah karya baru; berisi id berarti mengubah karya tersebut.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetFormKarya(
    idKarya: Int?,
    onTutup: () -> Unit,
    onTersimpan: (pesan: String) -> Unit,
    viewModel: FormKaryaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Form dikosongkan atau diisi data lama setiap bottom sheet dibuka.
    LaunchedEffect(idKarya) { viewModel.buka(idKarya) }

    // REQ-23: pemilih file hanya menampilkan dokumen PDF (Activity Result API, SRS 4.3).
    val pemilihPdf = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val (nama, ukuran) = infoBerkas(context, uri)
            viewModel.pilihBerkas(uri, nama, ukuran)
        }
    }

    // Berhasil: pesan server diteruskan ke Karya Saya, yang menutup bottom sheet dan memuat ulang daftar.
    LaunchedEffect(uiState.pesanBerhasil) {
        uiState.pesanBerhasil?.let {
            viewModel.berhasilSudahDiteruskan()
            onTersimpan(it)
        }
    }

    ModalBottomSheet(
        onDismissRequest = { if (!uiState.sedangMenyimpan) onTutup() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(if (uiState.modeUbah) R.string.judul_ubah_karya else R.string.judul_unggah_karya),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onTutup, enabled = !uiState.sedangMenyimpan) {
                    Icon(Icons.Filled.Close, contentDescription = "Tutup")
                }
            }

            // Pesan gagal dari server, misalnya "Belum ada reviewer di universitas" (REQ-25).
            uiState.pesanError?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            if (uiState.sedangMemuat) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }
                return@Column
            }

            OutlinedTextField(
                value = uiState.judul,
                onValueChange = viewModel::ubahJudul,
                label = { Text("Judul") },
                isError = uiState.errorJudul != null,
                supportingText = {
                    Text(uiState.errorJudul ?: "${uiState.judul.length}/${Validasi.MAKS_JUDUL}, minimal ${Validasi.MIN_JUDUL} karakter")
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.abstrak,
                onValueChange = viewModel::ubahAbstrak,
                label = { Text("Abstrak") },
                minLines = 4,
                isError = uiState.errorAbstrak != null,
                supportingText = {
                    Text(uiState.errorAbstrak ?: "${uiState.abstrak.trim().length} karakter, minimal ${Validasi.MIN_ABSTRAK}")
                },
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

            // Form ubah tanpa perubahan tidak dikirim, agar status karya tidak kembali Menunggu (REQ-27).
            if (!uiState.adaPerubahan) {
                Text(
                    text = "Belum ada perubahan. Ubah data atau ganti file PDF untuk menyimpan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Button(
                onClick = viewModel::simpan,
                enabled = !uiState.sedangMenyimpan && uiState.adaPerubahan,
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