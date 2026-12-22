package com.example.risti.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/**
 * Penanda sementara untuk halaman yang isinya dikerjakan pada sesi berikutnya.
 * onKeluar diisi untuk Profil, Review, dan Dashboard: halaman yang memuat tombol Keluar (SRS 3.4).
 */
@Composable
fun HalamanBelumTersedia(
    @StringRes judul: Int,
    modifier: Modifier = Modifier,
    onKeluar: (() -> Unit)? = null
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = stringResource(judul), style = MaterialTheme.typography.headlineSmall)
            Text(
                text = "Isi halaman ini dikerjakan pada sesi berikutnya.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onKeluar != null) {
                Spacer(Modifier.height(24.dp))
                OutlinedButton(
                    onClick = onKeluar,
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                    Text(text = "Keluar", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
    }
}