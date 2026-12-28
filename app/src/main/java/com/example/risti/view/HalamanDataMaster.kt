package com.example.risti.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.risti.view.route.DestinasiDataMaster

/** Urutan tab Data Master sesuai SRS 4.1. */
private val TAB_DATA_MASTER = listOf("Universitas", "Reviewer", "Kategori", "Jenis Karya")

/**
 * Menu Data Master admin (SRS 4.1): tab Universitas, Reviewer, Kategori, dan Jenis Karya,
 * berbentuk tombol pil yang dapat digeser (sesuai prototipe).
 * Setiap tab punya ViewModel sendiri dan memuat ulang datanya setiap kali dibuka.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanDataMaster(modifier: Modifier = Modifier) {
    val snackbarHostState = remember { SnackbarHostState() }
    // rememberSaveable: tab yang dipilih tetap sama setelah layar diputar.
    var tabDipilih by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text(stringResource(DestinasiDataMaster.titleRes)) }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TAB_DATA_MASTER.forEachIndexed { i, judul ->
                    FilterChip(
                        selected = i == tabDipilih,
                        onClick = { tabDipilih = i },
                        label = { Text(judul) },
                        shape = CircleShape,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            }

            when (tabDipilih) {
                0 -> TabUniversitas(snackbarHostState)
                1 -> TabReviewer(snackbarHostState)
                2 -> TabKategori(snackbarHostState)
                else -> TabJenisKarya(snackbarHostState)
            }
        }
    }
}