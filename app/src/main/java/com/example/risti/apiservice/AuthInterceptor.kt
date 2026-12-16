package com.example.risti.apiservice

import com.example.risti.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Menyisipkan header "Authorization: Bearer <access token>" ke setiap request (SRS 2.5, 4.4).
 * Jika belum login (token kosong), request dikirim apa adanya.
 */
class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        // OkHttp berjalan di thread jaringan, bukan coroutine, sehingga DataStore dibaca dengan runBlocking.
        val accessToken = runBlocking { tokenManager.ambilAccessToken() }

        val requestBertoken = if (accessToken != null && request.header("Authorization") == null) {
            request.newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        } else {
            request
        }
        return chain.proceed(requestBertoken)
    }
}