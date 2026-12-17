package com.example.risti.view.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.risti.view.HalamanLogin
import com.example.risti.view.komponen.HalamanBelumTersedia
import com.example.risti.view.route.DestinasiBeranda
import com.example.risti.view.route.DestinasiDashboard
import com.example.risti.view.route.DestinasiDataMaster
import com.example.risti.view.route.DestinasiKaryaSaya
import com.example.risti.view.route.DestinasiKoleksi
import com.example.risti.view.route.DestinasiLogin
import com.example.risti.view.route.DestinasiPilihan
import com.example.risti.view.route.DestinasiProfil
import com.example.risti.view.route.DestinasiRegister
import com.example.risti.view.route.DestinasiReview
import com.example.risti.view.HalamanRegister
import com.example.risti.view.HalamanSplash
import com.example.risti.view.route.DestinasiSplash

@Composable
fun RisTIApp(navController: NavHostController = rememberNavController()) {
    HostNavigasi(navController = navController)
}

/** Halaman utama sesuai peran (REQ-04, REQ-07). */
fun halamanAwal(peran: String): String = when (peran) {
    "reviewer" -> DestinasiReview.route
    "admin" -> DestinasiDashboard.route
    else -> DestinasiBeranda.route
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiSplash.route,
        modifier = modifier
    ) {
        composable(DestinasiSplash.route) {
            HalamanSplash(
                sesiDiperiksa = { peran ->
                    val tujuan = if (peran != null) halamanAwal(peran) else DestinasiLogin.route
                    navController.navigate(tujuan) {
                        // Splash dibuang dari riwayat: tombol Back tidak kembali ke Splash.
                        popUpTo(DestinasiSplash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(DestinasiLogin.route) {
            HalamanLogin(
                keRegister = { navController.navigate(DestinasiRegister.route) },
                loginBerhasil = { peran ->
                    navController.navigate(halamanAwal(peran)) {
                        // Login dibuang dari riwayat: tombol Back tidak kembali ke Login.
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                }
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(
                keLogin = { navController.popBackStack() },
                // REQ-03: setelah berhasil, kembali ke halaman login.
                registerBerhasil = { navController.popBackStack() }
            )
        }

        // Mahasiswa
        composable(DestinasiBeranda.route) { HalamanBelumTersedia(DestinasiBeranda.titleRes) }
        composable(DestinasiKaryaSaya.route) { HalamanBelumTersedia(DestinasiKaryaSaya.titleRes) }
        composable(DestinasiKoleksi.route) { HalamanBelumTersedia(DestinasiKoleksi.titleRes) }
        composable(DestinasiProfil.route) { HalamanBelumTersedia(DestinasiProfil.titleRes) }

        // Reviewer
        composable(DestinasiReview.route) { HalamanBelumTersedia(DestinasiReview.titleRes) }

        // Admin
        composable(DestinasiDashboard.route) { HalamanBelumTersedia(DestinasiDashboard.titleRes) }
        composable(DestinasiDataMaster.route) { HalamanBelumTersedia(DestinasiDataMaster.titleRes) }
        composable(DestinasiPilihan.route) { HalamanBelumTersedia(DestinasiPilihan.titleRes) }
    }
}