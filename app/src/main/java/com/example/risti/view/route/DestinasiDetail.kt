package com.example.risti.view.route

import com.example.risti.R

/**
 * Halaman detail karya (SRS 3.6). Pola praktikum: rute dengan argumen id,
 * misalnya "detail_karya/5"; ViewModel membaca id dari SavedStateHandle.
 */
object DestinasiDetail : DestinasiNavigasi {
    override val route = "detail_karya"
    override val titleRes = R.string.judul_detail
    const val idKaryaArg = "idKarya"
    val routeWithArgs = "$route/{$idKaryaArg}"
}
