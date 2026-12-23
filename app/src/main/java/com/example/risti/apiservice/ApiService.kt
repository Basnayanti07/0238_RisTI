package com.example.risti.apiservice

import com.example.risti.modeldata.ApiResponse
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.LoginData
import com.example.risti.modeldata.LoginRequest
import com.example.risti.modeldata.Pengguna
import com.example.risti.modeldata.Referensi
import com.example.risti.modeldata.RefreshData
import com.example.risti.modeldata.RefreshRequest
import com.example.risti.modeldata.RegisterRequest
import com.example.risti.modeldata.Universitas
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Streaming

/**
 * Endpoint RisTI API (SRS 4.4). Base URL: http://10.0.2.2/0238_API_RisTI/
 * Token ditambahkan otomatis oleh AuthInterceptor, jadi tidak ditulis di sini.
 */
interface ApiService {

    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): ApiResponse<Pengguna>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): ApiResponse<LoginData>

    @POST("auth/logout")
    suspend fun logout(@Body body: RefreshRequest): ApiResponse<Unit>

    @GET("universitas")
    suspend fun daftarUniversitas(@Query("q") q: String? = null): ApiResponse<List<Universitas>>

    // ------------------------------------------------------------------
    // Beranda (REQ-12..16). Parameter bernilai null tidak ikut dikirim.
    // ------------------------------------------------------------------

    @GET("karya")
    suspend fun daftarKarya(
        @Query("q") q: String? = null,
        @Query("universitas") universitasId: Int? = null,
        @Query("jenis") jenisId: Int? = null,
        @Query("kategori") kategoriId: Int? = null
    ): ApiResponse<List<Karya>>

    @GET("karya-pilihan")
    suspend fun karyaPilihan(): ApiResponse<List<KaryaPilihan>>

    @GET("kategori")
    suspend fun daftarKategori(): ApiResponse<List<Referensi>>

    @GET("jenis-karya")
    suspend fun daftarJenisKarya(): ApiResponse<List<Referensi>>

    // ------------------------------------------------------------------
    // Detail karya (REQ-17..19)
    // ------------------------------------------------------------------

    @GET("karya/{id}")
    suspend fun detailKarya(@Path("id") id: Int): ApiResponse<Karya>

    /** File PDF mentah; @Streaming agar tidak seluruhnya ditampung di memori sekaligus. */
    @Streaming
    @GET("karya/{id}/berkas")
    suspend fun unduhBerkas(@Path("id") id: Int): ResponseBody
}

/**
 * Khusus untuk TokenAuthenticator. Dipisah dari ApiService karena dipanggil secara
 * sinkron (Call, bukan suspend) dan memakai OkHttp tanpa authenticator, supaya
 * penolakan refresh token tidak memicu refresh berulang tanpa henti.
 */
interface LayananRefreshToken {

    @POST("auth/refresh")
    fun refresh(@Body body: RefreshRequest): Call<ApiResponse<RefreshData>>
}
