package com.example.risti.view.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

/** Penanda sementara untuk halaman yang isinya dikerjakan pada sesi berikutnya. */
@Composable
fun HalamanBelumTersedia(@StringRes judul: Int, modifier: Modifier = Modifier) {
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
        }
    }
}