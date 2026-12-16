package com.example.risti.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Skema warna RisTI: Hijau UMY dominan, putih, dan emas sebagai aksen (sesuai prototipe).
 * Hanya mode terang, dan dynamic color (warna dari wallpaper Android 12+) tidak dipakai
 * supaya Hijau UMY tampil sama di semua perangkat.
 */
private val SkemaWarnaRisTI = lightColorScheme(
    primary = HijauUmy,
    onPrimary = Color.White,
    primaryContainer = HijauMuda,
    onPrimaryContainer = HijauTua,
    secondary = HijauUmy,
    onSecondary = Color.White,
    secondaryContainer = HijauMuda,
    onSecondaryContainer = HijauTua,
    tertiary = Emas,
    onTertiary = Color.White,
    background = LatarAplikasi,
    onBackground = TeksUtama,
    surface = Permukaan,
    onSurface = TeksUtama,
    surfaceVariant = Color(0xFFE7EEE7),
    onSurfaceVariant = TeksRedup,
    surfaceContainerLowest = Permukaan,
    surfaceContainerLow = Color(0xFFF3F6F2),
    surfaceContainer = Color(0xFFEAF1EA),
    surfaceContainerHigh = Color(0xFFE7EEE7),
    surfaceContainerHighest = Color(0xFFE1E8E1),
    outline = GarisInput,
    outlineVariant = GarisTepi,
    error = MerahError,
    onError = Color.White,
    errorContainer = MerahErrorMuda,
    onErrorContainer = DitolakTeks,
)

@Composable
fun RisTITheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SkemaWarnaRisTI,
        typography = Typography,
        content = content
    )
}