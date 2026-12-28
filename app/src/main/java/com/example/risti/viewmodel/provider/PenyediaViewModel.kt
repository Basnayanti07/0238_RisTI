package com.example.risti.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.risti.repositori.AplikasiRisTI
import com.example.risti.viewmodel.AplikasiViewModel
import com.example.risti.viewmodel.BerandaViewModel
import com.example.risti.viewmodel.DashboardViewModel
import com.example.risti.viewmodel.DetailViewModel
import com.example.risti.viewmodel.FormKaryaViewModel
import com.example.risti.viewmodel.JenisKaryaAdminViewModel
import com.example.risti.viewmodel.KaryaPilihanAdminViewModel
import com.example.risti.viewmodel.KaryaSayaViewModel
import com.example.risti.viewmodel.KategoriAdminViewModel
import com.example.risti.viewmodel.KoleksiViewModel
import com.example.risti.viewmodel.LoginViewModel
import com.example.risti.viewmodel.PdfViewModel
import com.example.risti.viewmodel.ProfilViewModel
import com.example.risti.viewmodel.RegisterViewModel
import com.example.risti.viewmodel.ReviewViewModel
import com.example.risti.viewmodel.ReviewerAdminViewModel
import com.example.risti.viewmodel.SplashViewModel
import com.example.risti.viewmodel.UniversitasAdminViewModel

/** Pembuat semua ViewModel (pola praktikum). Satu initializer per ViewModel. */
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiRisTI().container.repositoriAuth) }
        initializer { RegisterViewModel(aplikasiRisTI().container.repositoriAuth) }
        initializer { SplashViewModel(aplikasiRisTI().container.repositoriAuth) }
        initializer { AplikasiViewModel(aplikasiRisTI().container.repositoriAuth) }
        initializer {
            BerandaViewModel(
                aplikasiRisTI().container.repositoriKarya,
                aplikasiRisTI().container.repositoriAuth
            )
        }
        initializer {
            DetailViewModel(
                createSavedStateHandle(),
                aplikasiRisTI().container.repositoriKarya,
                aplikasiRisTI().container.repositoriAuth,
                aplikasiRisTI().container.riwayatBacaan,
                aplikasiRisTI().container.repositoriKoleksi
            )
        }
        initializer { KaryaSayaViewModel(aplikasiRisTI().container.repositoriKarya) }
        initializer { FormKaryaViewModel(aplikasiRisTI().container.repositoriKarya) }
        initializer { ReviewViewModel(aplikasiRisTI().container.repositoriReview) }
        initializer { KoleksiViewModel(aplikasiRisTI().container.repositoriKoleksi) }
        initializer {
            ProfilViewModel(
                aplikasiRisTI().container.repositoriAuth,
                aplikasiRisTI().container.riwayatBacaan
            )
        }
        initializer {
            PdfViewModel(
                createSavedStateHandle(),
                aplikasiRisTI().container.repositoriReview
            )
        }

        // Admin
        initializer {
            DashboardViewModel(
                aplikasiRisTI().container.repositoriAdmin,
                aplikasiRisTI().container.repositoriAuth
            )
        }
        initializer { UniversitasAdminViewModel(aplikasiRisTI().container.repositoriAdmin) }
        initializer { ReviewerAdminViewModel(aplikasiRisTI().container.repositoriAdmin) }
        initializer { KategoriAdminViewModel(aplikasiRisTI().container.repositoriAdmin) }
        initializer { JenisKaryaAdminViewModel(aplikasiRisTI().container.repositoriAdmin) }
        initializer { KaryaPilihanAdminViewModel(aplikasiRisTI().container.repositoriAdmin) }
    }
}

/** Mengambil AplikasiRisTI (yang menyimpan container) dari CreationExtras. */
fun CreationExtras.aplikasiRisTI(): AplikasiRisTI =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiRisTI)