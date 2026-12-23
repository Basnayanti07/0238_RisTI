package com.example.risti.apiservice

import com.example.risti.modeldata.ApiResponse
import com.example.risti.modeldata.DaftarReview
import com.example.risti.modeldata.HasilReview
import com.example.risti.modeldata.IdKarya
import com.example.risti.modeldata.IdKoleksi
import com.example.risti.modeldata.Karya
import com.example.risti.modeldata.KaryaPilihan
import com.example.risti.modeldata.Koleksi
import com.example.risti.modeldata.LoginData
import com.example.risti.modeldata.LoginRequest
import com.example.risti.modeldata.Pengguna
import com.example.risti.modeldata.Referensi
import com.example.risti.modeldata.RefreshData
import com.example.risti.modeldata.RefreshRequest
import com.example.risti.modeldata.RegisterRequest
import com.example.risti.modeldata.SimpanKoleksiRequest
import com.example.risti.modeldata.UbahCatatanRequest
import com.example.risti.modeldata.UbahStatusRequest
import com.example.risti.modeldata.Universitas
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.PartMap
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

    // ------------------------------------------------------------------
    // Karya Saya (REQ-22..29). Unggah dan ubah memakai multipart dengan POST,
    // karena PHP tidak membaca file pada request PUT (SRS 4.4).
    // ------------------------------------------------------------------

    @GET("karya/saya")
    suspend fun karyaSaya(@Query("q") q: String? = null): ApiResponse<List<Karya>>

    @Multipart
    @POST("karya")
    suspend fun unggahKarya(
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part berkas: MultipartBody.Part
    ): ApiResponse<IdKarya>

    /** berkas null berarti file PDF lama tetap dipakai (REQ-27). */
    @Multipart
    @POST("karya/{id}")
    suspend fun ubahKarya(
        @Path("id") id: Int,
        @PartMap data: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part berkas: MultipartBody.Part?
    ): ApiResponse<IdKarya>

    @DELETE("karya/{id}")
    suspend fun hapusKarya(@Path("id") id: Int): ApiResponse<Unit>

    // ------------------------------------------------------------------
    // Koleksi (REQ-30..33). Hanya untuk mahasiswa.
    // ------------------------------------------------------------------

    @GET("koleksi")
    suspend fun daftarKoleksi(@Query("q") q: String? = null): ApiResponse<List<Koleksi>>

    @POST("koleksi")
    suspend fun simpanKoleksi(@Body body: SimpanKoleksiRequest): ApiResponse<IdKoleksi>

    @PUT("koleksi/{id}")
    suspend fun ubahCatatanKoleksi(
        @Path("id") id: Int,
        @Body body: UbahCatatanRequest
    ): ApiResponse<IdKoleksi>

    @DELETE("koleksi/{id}")
    suspend fun hapusKoleksi(@Path("id") id: Int): ApiResponse<Unit>

    // ------------------------------------------------------------------
    // Review (REQ-37..41). Hanya untuk peran reviewer.
    // ------------------------------------------------------------------

    @GET("review/karya")
    suspend fun karyaReview(
        @Query("status") status: String? = null,
        @Query("q") q: String? = null
    ): ApiResponse<DaftarReview>

    @PATCH("review/karya/{id}/status")
    suspend fun ubahStatusReview(
        @Path("id") id: Int,
        @Body body: UbahStatusRequest
    ): ApiResponse<HasilReview>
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