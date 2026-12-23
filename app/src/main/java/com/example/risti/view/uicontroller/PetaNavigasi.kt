package com.example.risti.view.uicontroller

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.risti.view.HalamanBeranda
import com.example.risti.view.HalamanDetail
import com.example.risti.view.HalamanFormKarya
import com.example.risti.view.HalamanKaryaSaya
import com.example.risti.view.HalamanKoleksi
import com.example.risti.view.HalamanLogin
import com.example.risti.view.HalamanPdf
import com.example.risti.view.HalamanProfil
import com.example.risti.view.HalamanRegister
import com.example.risti.view.HalamanReview
import com.example.risti.view.HalamanSplash
import com.example.risti.view.komponen.HalamanBelumTersedia
import com.example.risti.view.route.DestinasiBeranda
import com.example.risti.view.route.DestinasiDashboard
import com.example.risti.view.route.DestinasiDataMaster
import com.example.risti.view.route.DestinasiDetail
import com.example.risti.view.route.DestinasiFormKarya
import com.example.risti.view.route.DestinasiKaryaSaya
import com.example.risti.view.route.DestinasiKoleksi
import com.example.risti.view.route.DestinasiLogin
import com.example.risti.view.route.DestinasiNavigasi
import com.example.risti.view.route.DestinasiPdf
import com.example.risti.view.route.DestinasiPilihan
import com.example.risti.view.route.DestinasiProfil
import com.example.risti.view.route.DestinasiRegister
import com.example.risti.view.route.DestinasiReview
import com.example.risti.view.route.DestinasiSplash
import com.example.risti.viewmodel.AplikasiViewModel
import com.example.risti.viewmodel.provider.PenyediaViewModel

/** Satu menu di bottom bar. */
private data class MenuBawah(val tujuan: DestinasiNavigasi, val ikon: ImageVector)

private val menuMahasiswa = listOf(
    MenuBawah(DestinasiBeranda, Icons.Filled.Home),
    MenuBawah(DestinasiKaryaSaya, Icons.Filled.Description),
    MenuBawah(DestinasiKoleksi, Icons.Filled.Bookmark),
    MenuBawah(DestinasiProfil, Icons.Filled.Person)
)
private val menuReviewer = listOf(
    MenuBawah(DestinasiBeranda, Icons.Filled.Home),
    MenuBawah(DestinasiReview, Icons.Filled.RateReview)
)
private val menuAdmin = listOf(
    MenuBawah(DestinasiDashboard, Icons.Filled.Dashboard),
    MenuBawah(DestinasiDataMaster, Icons.Filled.Storage),
    MenuBawah(DestinasiPilihan, Icons.Filled.Star)
)

/** Menu bawah sesuai peran (SRS: mahasiswa 4 menu, reviewer 2, admin 3). */
private fun menuUntuk(peran: String?): List<MenuBawah> = when (peran) {
    "mahasiswa" -> menuMahasiswa
    "reviewer" -> menuReviewer
    "admin" -> menuAdmin
    else -> emptyList()
}

/** Halaman utama sesuai peran (REQ-04, REQ-07). */
fun halamanAwal(peran: String): String = when (peran) {
    "reviewer" -> DestinasiReview.route
    "admin" -> DestinasiDashboard.route
    else -> DestinasiBeranda.route
}

@Composable
fun RisTIApp(
    navController: NavHostController = rememberNavController(),
    viewModel: AplikasiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val peran by viewModel.peran.collectAsState()
    val entri by navController.currentBackStackEntryAsState()
    val ruteSekarang = entri?.destination?.route

    val peranSekarang = peran
    val menu = menuUntuk(peranSekarang)
    val tampilkanMenu = peranSekarang != null && menu.any { it.tujuan.route == ruteSekarang }

    // REQ-09..11: jika sesi berakhir (Keluar atau refresh token ditolak), buka Login
    // dan hapus seluruh riwayat halaman agar tombol Back tidak bisa kembali.
    var peranSebelumnya by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(peranSekarang) {
        if (peranSebelumnya != null && peranSekarang == null) {
            navController.navigate(DestinasiLogin.route) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
        peranSebelumnya = peranSekarang
    }

    Scaffold(
        // Status bar diurus Scaffold di tiap halaman, jadi Scaffold luar tidak menambah jarak.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (tampilkanMenu && peranSekarang != null) {
                NavigationBar {
                    menu.forEach { item ->
                        NavigationBarItem(
                            selected = ruteSekarang == item.tujuan.route,
                            onClick = {
                                navController.navigate(item.tujuan.route) {
                                    // Riwayat tidak menumpuk saat berpindah menu.
                                    popUpTo(halamanAwal(peranSekarang)) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.ikon, contentDescription = null) },
                            label = { Text(stringResource(item.tujuan.titleRes)) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        HostNavigasi(
            navController = navController,
            onKeluar = viewModel::keluar,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    onKeluar: () -> Unit,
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

        // Mahasiswa dan reviewer
        composable(DestinasiBeranda.route) {
            HalamanBeranda(
                keDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") }
            )
        }
        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.idKaryaArg) { type = NavType.IntType })
        ) {
            // REQ-21: kembali ke halaman asal (Beranda, Koleksi, atau Riwayat Bacaan).
            HalamanDetail(kembali = { navController.navigateUp() })
        }

        // Mahasiswa
        composable(DestinasiKaryaSaya.route) {
            HalamanKaryaSaya(
                keUnggah = { navController.navigate(DestinasiFormKarya.route) },
                keUbah = { id ->
                    navController.navigate("${DestinasiFormKarya.route}?${DestinasiFormKarya.idKaryaArg}=$id")
                },
                keDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") }
            )
        }
        composable(
            route = DestinasiFormKarya.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiFormKarya.idKaryaArg) {
                    type = NavType.IntType
                    defaultValue = DestinasiFormKarya.TANPA_ID
                }
            )
        ) {
            HalamanFormKarya(kembali = { navController.navigateUp() })
        }
        composable(DestinasiKoleksi.route) {
            HalamanKoleksi(keDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") })
        }
        composable(DestinasiProfil.route) {
            HalamanProfil(
                keDetail = { id -> navController.navigate("${DestinasiDetail.route}/$id") },
                onKeluar = onKeluar
            )
        }

        // Reviewer
        composable(DestinasiReview.route) {
            HalamanReview(
                keLihatPdf = { id -> navController.navigate("${DestinasiPdf.route}/$id") },
                onKeluar = onKeluar
            )
        }
        composable(
            route = DestinasiPdf.routeWithArgs,
            arguments = listOf(navArgument(DestinasiPdf.idKaryaArg) { type = NavType.IntType })
        ) {
            HalamanPdf(kembali = { navController.navigateUp() })
        }

        // Admin
        composable(DestinasiDashboard.route) {
            HalamanBelumTersedia(DestinasiDashboard.titleRes, onKeluar = onKeluar)
        }
        composable(DestinasiDataMaster.route) { HalamanBelumTersedia(DestinasiDataMaster.titleRes) }
        composable(DestinasiPilihan.route) { HalamanBelumTersedia(DestinasiPilihan.titleRes) }
    }
}