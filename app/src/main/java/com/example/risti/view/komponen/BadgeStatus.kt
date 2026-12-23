package com.example.risti.view.komponen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.risti.ui.theme.DisetujuiLatar
import com.example.risti.ui.theme.DisetujuiTeks
import com.example.risti.ui.theme.DitolakLatar
import com.example.risti.ui.theme.DitolakTeks
import com.example.risti.ui.theme.MenungguLatar
import com.example.risti.ui.theme.MenungguTeks

/** Badge status karya: Menunggu (kuning), Disetujui (hijau), Ditolak (merah). REQ-22. */
@Composable
fun BadgeStatus(status: String, modifier: Modifier = Modifier) {
    val (latar, teks) = when (status) {
        "Disetujui" -> DisetujuiLatar to DisetujuiTeks
        "Ditolak" -> DitolakLatar to DitolakTeks
        else -> MenungguLatar to MenungguTeks
    }
    Text(
        text = status,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = teks,
        modifier = modifier
            .background(latar, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 3.dp)
    )
}