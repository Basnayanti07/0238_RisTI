package com.example.risti.apiservice

import com.example.risti.modeldata.ApiResponse
import com.example.risti.modeldata.LoginData
import com.example.risti.modeldata.LoginRequest
import com.example.risti.modeldata.Pengguna
import com.example.risti.modeldata.RefreshData
import com.example.risti.modeldata.RefreshRequest
import com.example.risti.modeldata.RegisterRequest
import com.example.risti.modeldata.Universitas
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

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