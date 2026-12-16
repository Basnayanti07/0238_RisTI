package com.example.risti.ui.theme

import androidx.compose.ui.graphics.Color

// Warna utama aplikasi, diambil dari prototipe RisTI.
val HijauUmy = Color(0xFF0B6B3A)
val HijauMuda = Color(0xFFD3EDDB)
val HijauTua = Color(0xFF05381D)
val Emas = Color(0xFFB8892B)

val LatarAplikasi = Color(0xFFF5F8F4)
val Permukaan = Color(0xFFFFFFFF)
val TeksUtama = Color(0xFF18201A)
val TeksRedup = Color(0xFF5C695F)
val GarisTepi = Color(0xFFDCE3DC)
val GarisInput = Color(0xFF8A978D)

val MerahError = Color(0xFFB3261E)
val MerahErrorMuda = Color(0xFFFBE6E3)

// Badge status karya (Menunggu, Disetujui, Ditolak).
val MenungguLatar = Color(0xFFFFF0C9)
val MenungguTeks = Color(0xFF7A4E00)
val DisetujuiLatar = HijauMuda
val DisetujuiTeks = HijauTua
val DitolakLatar = MerahErrorMuda
val DitolakTeks = Color(0xFF8C1D18)

/**
 * Lima warna tetap banner karya pilihan (REQ-61, BR-08).
 * Nilai hex inilah yang disimpan di kolom karya_pilihan.warna.
 */
data class WarnaBanner(val nama: String, val hex: String, val warna: Color)

val DaftarWarnaBanner = listOf(
    WarnaBanner("Hijau UMY", "#0B6B3A", Color(0xFF0B6B3A)),
    WarnaBanner("Emas", "#B8892B", Color(0xFFB8892B)),
    WarnaBanner("Teal", "#0F7C7A", Color(0xFF0F7C7A)),
    WarnaBanner("Biru", "#1F4E9E", Color(0xFF1F4E9E)),
    WarnaBanner("Marun", "#7A1F2B", Color(0xFF7A1F2B)),
)

/** Mengubah hex dari server menjadi Color; nilai tak dikenal jatuh ke Hijau UMY. */
fun warnaBannerDariHex(hex: String): Color =
    DaftarWarnaBanner.firstOrNull { it.hex.equals(hex, ignoreCase = true) }?.warna ?: HijauUmy