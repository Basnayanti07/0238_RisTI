package com.example.risti.apiservice

import com.example.risti.local.TokenManager
import com.example.risti.modeldata.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * Dipanggil OkHttp otomatis saat server membalas 401.
 * - Refresh berhasil: access token baru disimpan dan request yang gagal diulang (REQ-08).
 * - Refresh token ditolak: sesi di perangkat dihapus; aplikasi yang mengamati
 *   TokenManager.sesi lalu kembali ke halaman login (REQ-09).
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val layananRefresh: LayananRefreshToken
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // 401 dari login/register/refresh berarti data salah, bukan token kedaluwarsa.
        val path = response.request.url.encodedPath
        if (path.endsWith("auth/login") || path.endsWith("auth/register") || path.endsWith("auth/refresh")) {
            return null
        }
        // Request tanpa token (belum login) tidak perlu di-refresh.
        val tokenLama = response.request.header("Authorization")?.removePrefix("Bearer ") ?: return null
        // Sudah pernah diulang sekali dan tetap 401: berhenti agar tidak berputar.
        if (response.priorResponse != null) return null

        synchronized(this) {
            // Jika request lain sudah memperbarui token selama menunggu, cukup pakai token itu.
            val tokenSekarang = runBlocking { tokenManager.ambilAccessToken() }
            if (tokenSekarang != null && tokenSekarang != tokenLama) {
                return ulangiDengan(response, tokenSekarang)
            }

            val refreshToken = runBlocking { tokenManager.ambilRefreshToken() } ?: return null

            val hasil = try {
                layananRefresh.refresh(RefreshRequest(refreshToken)).execute()
            } catch (e: IOException) {
                return null // server tidak terjangkau: sesi tetap disimpan
            }

            val accessTokenBaru = hasil.body()?.data?.accessToken
            if (hasil.isSuccessful && accessTokenBaru != null) {
                runBlocking { tokenManager.perbaruiAccessToken(accessTokenBaru) }
                return ulangiDengan(response, accessTokenBaru)
            }

            if (hasil.code() == 401) {
                runBlocking { tokenManager.hapusSesi() } // REQ-09
            }
            return null
        }
    }

    private fun ulangiDengan(response: Response, accessToken: String): Request =
        response.request.newBuilder()
            .header("Authorization", "Bearer $accessToken")
            .build()
}