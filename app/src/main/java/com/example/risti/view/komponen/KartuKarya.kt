package com.example.risti.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.risti.modeldata.Karya
import com.example.risti.ui.theme.HijauMuda
import com.example.risti.ui.theme.HijauTua

/**
 * Kartu satu karya untuk Beranda.
 * REQ-14: memuat nama penulis, asal universitas, dan tahun, misalnya "Rina · TI UMY · 2026".
 */
@Composable
fun KartuKarya(
    karya: Karya,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // SRS 4.1: ikon sesuai jenis karya.
            IkonJenis(karya.jenis)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = karya.judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        karya.penulis,
                        karya.universitasSingkatan?.let(::labelAsal) ?: karya.universitas,
                        karya.tahun.toString()
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    LabelKecil(karya.jenis)
                    LabelKecil(karya.kategori)
                }
            }
        }
    }
}

/**
 * SRS 4.1: ikon sesuai jenis karya pada kartu karya.
 * Skripsi = topi wisuda, Jurnal = buku terbuka, jenis lain (misalnya Makalah) = dokumen.
 */
fun ikonJenis(jenis: String): ImageVector = when {
    jenis.contains("skripsi", ignoreCase = true) -> Icons.Filled.School
    jenis.contains("jurnal", ignoreCase = true) -> Icons.AutoMirrored.Filled.MenuBook
    else -> Icons.Filled.Description
}

/** Ikon jenis karya dalam kotak hijau muda, dipakai di semua kartu karya. */
@Composable
fun IkonJenis(jenis: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .background(HijauMuda, RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ikonJenis(jenis),
            contentDescription = jenis,
            tint = HijauTua,
            modifier = Modifier.size(22.dp)
        )
    }
}

/**
 * REQ-14: asal penulis ditulis bersama program studinya, misalnya "TI UMY",
 * karena seluruh karya RisTI berasal dari Program Studi Teknologi Informasi.
 */
fun labelAsal(singkatanUniversitas: String): String = "TI $singkatanUniversitas"

/** Label kecil berlatar hijau muda untuk jenis karya dan kategori. */
@Composable
fun LabelKecil(teks: String, modifier: Modifier = Modifier) {
    Text(
        text = teks,
        style = MaterialTheme.typography.labelSmall,
        color = HijauTua,
        modifier = modifier
            .background(HijauMuda, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}