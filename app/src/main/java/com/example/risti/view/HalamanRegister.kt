package com.example.risti.view

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.risti.modeldata.Universitas
import com.example.risti.view.komponen.KepalaAuth
import com.example.risti.view.komponen.KolomPassword
import com.example.risti.viewmodel.RegisterViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/**
 * Halaman registrasi mahasiswa (REQ-01..03): nama, NIM, universitas, email, password,
 * tombol Daftar, dan tautan Masuk untuk kembali ke halaman login.
 */
@Composable
fun HalamanRegister(
    keLogin: () -> Unit,
    registerBerhasil: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // REQ-03: tampilkan pesan berhasil, lalu buka halaman login.
    // Toast dipakai karena tetap terlihat setelah halaman berpindah ke Login.
    LaunchedEffect(uiState.pesanBerhasil) {
        uiState.pesanBerhasil?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            registerBerhasil()
        }
    }
    // REQ-02: pesan dari server, misalnya "Email sudah terdaftar" atau "NIM sudah terdaftar".
    LaunchedEffect(uiState.pesanError) {
        uiState.pesanError?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSudahDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            KepalaAuth(subjudul = "Daftar akun mahasiswa")
            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = uiState.nama,
                onValueChange = viewModel::ubahNama,
                label = { Text("Nama") },
                singleLine = true,
                isError = uiState.errorNama != null,
                supportingText = { uiState.errorNama?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.nim,
                onValueChange = viewModel::ubahNim,
                label = { Text("NIM") },
                singleLine = true,
                isError = uiState.errorNim != null,
                supportingText = { uiState.errorNim?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            PilihanUniversitas(
                daftar = uiState.daftarUniversitas,
                terpilih = uiState.universitas,
                error = uiState.errorUniversitas,
                onPilih = viewModel::pilihUniversitas,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.email,
                onValueChange = viewModel::ubahEmail,
                label = { Text("Email") },
                singleLine = true,
                isError = uiState.errorEmail != null,
                supportingText = { uiState.errorEmail?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            KolomPassword(
                value = uiState.password,
                onValueChange = viewModel::ubahPassword,
                label = "Password",
                error = uiState.errorPassword,
                teksBantuan = "Minimal 8 karakter",
                modifier = Modifier.fillMaxWidth()
            )

            // Konfirmasi hanya dicocokkan di aplikasi untuk mencegah salah ketik; tidak dikirim ke server.
            KolomPassword(
                value = uiState.konfirmasiPassword,
                onValueChange = viewModel::ubahKonfirmasiPassword,
                label = "Ulangi password",
                error = uiState.errorKonfirmasi,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { viewModel.daftar() }),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = viewModel::daftar,
                enabled = !uiState.sedangMemuat,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text("Daftar")
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Sudah punya akun?",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(onClick = keLogin) { Text("Masuk") }
            }
        }
    }
}

/** Dropdown universitas hasil impor PDDikti (REQ-01, BR-15). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PilihanUniversitas(
    daftar: List<Universitas>,
    terpilih: Universitas?,
    error: String?,
    onPilih: (Universitas) -> Unit,
    modifier: Modifier = Modifier
) {
    var terbuka by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = terbuka,
        onExpandedChange = { terbuka = it },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = terpilih?.nama ?: "",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text("Universitas") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = terbuka) },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = terbuka,
            onDismissRequest = { terbuka = false }
        ) {
            if (daftar.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("Memuat daftar universitas...") },
                    onClick = {},
                    enabled = false
                )
            }
            daftar.forEach { universitas ->
                DropdownMenuItem(
                    text = { Text(universitas.nama) },
                    onClick = {
                        onPilih(universitas)
                        terbuka = false
                    }
                )
            }
        }
    }
}