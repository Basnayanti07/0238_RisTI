package com.example.risti.view.route

import com.example.risti.R

/**
 * Form unggah dan ubah karya (SRS 3.7) dalam satu halaman.
 * "form_karya" untuk unggah baru; "form_karya?idKarya=5" untuk mengubah karya 5.
 */
object DestinasiFormKarya : DestinasiNavigasi {
    override val route = "form_karya"
    override val titleRes = R.string.judul_unggah_karya
    const val idKaryaArg = "idKarya"
    val routeWithArgs = "$route?$idKaryaArg={$idKaryaArg}"

    /** Nilai idKarya saat argumen tidak dikirim, artinya mode unggah baru. */
    const val TANPA_ID = -1
}