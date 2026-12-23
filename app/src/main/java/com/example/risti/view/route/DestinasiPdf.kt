package com.example.risti.view.route

import com.example.risti.R

/** Pembaca PDF karya untuk reviewer (REQ-38), misalnya "pdf_karya/5". */
object DestinasiPdf : DestinasiNavigasi {
    override val route = "pdf_karya"
    override val titleRes = R.string.judul_pdf
    const val idKaryaArg = "idKarya"
    val routeWithArgs = "$route/{$idKaryaArg}"
}