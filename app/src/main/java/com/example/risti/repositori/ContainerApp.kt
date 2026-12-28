package com.example.risti.repositori

import android.app.Application
import android.content.Context
import com.example.risti.apiservice.ApiService
import com.example.risti.apiservice.AuthInterceptor
import com.example.risti.apiservice.LayananRefreshToken
import com.example.risti.apiservice.TokenAuthenticator
import com.example.risti.local.RiwayatBacaan
import com.example.risti.local.TokenManager
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

/** Wadah dependensi aplikasi (pola praktikum QuestAPI). Repositori per fitur ditambahkan di sini. */
interface ContainerApp {
    val tokenManager: TokenManager
    val apiService: ApiService
    val repositoriAuth: RepositoriAuth
    val repositoriKarya: RepositoriKarya
    val riwayatBacaan: RiwayatBacaan
    val repositoriReview: RepositoriReview
    val repositoriKoleksi: RepositoriKoleksi
    val repositoriAdmin: RepositoriAdmin
}

class DefaultContainerApp(private val context: Context) : ContainerApp {

    /** XAMPP di laptop diakses dari emulator lewat 10.0.2.2 (SRS 4.4). Wajib diakhiri "/". */
    private val baseUrl = "http://10.0.2.2/0238_API_RisTI/"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    override val tokenManager: TokenManager = TokenManager(context)

    /** Mencetak request dan respons di Logcat (tag okhttp.OkHttpClient) untuk pengujian. */
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    /** Client khusus /auth/refresh: tanpa AuthInterceptor dan tanpa TokenAuthenticator. */
    private val layananRefresh: LayananRefreshToken by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(OkHttpClient.Builder().addInterceptor(logging).build())
            .build()
            .create(LayananRefreshToken::class.java)
    }

    /** Client utama: menyisipkan token (interceptor) dan memperbaruinya saat 401 (authenticator). */
    private val klien: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(logging)
            .authenticator(TokenAuthenticator(tokenManager, layananRefresh))
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(klien)
            .build()
    }

    override val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    override val repositoriAuth: RepositoriAuth by lazy {
        JaringanRepositoriAuth(apiService, tokenManager)
    }

    override val repositoriKarya: RepositoriKarya by lazy {
        JaringanRepositoriKarya(apiService, context)
    }

    override val riwayatBacaan: RiwayatBacaan = RiwayatBacaan(context)

    override val repositoriReview: RepositoriReview by lazy {
        JaringanRepositoriReview(apiService, context)
    }

    override val repositoriKoleksi: RepositoriKoleksi by lazy {
        JaringanRepositoriKoleksi(apiService)
    }

    override val repositoriAdmin: RepositoriAdmin by lazy {
        JaringanRepositoriAdmin(apiService)
    }
}

/** Dibuat Android sekali saat aplikasi dibuka; didaftarkan di AndroidManifest (android:name). */
class AplikasiRisTI : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}