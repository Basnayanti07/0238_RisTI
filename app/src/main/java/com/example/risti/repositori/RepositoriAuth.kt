package com.example.risti.repositori

import com.example.risti.apiservice.ApiService
import com.example.risti.local.SesiPengguna
import com.example.risti.local.TokenManager
import com.example.risti.modeldata.LoginRequest
import com.example.risti.modeldata.RefreshRequest
import com.example.risti.modeldata.RegisterRequest
import com.example.risti.modeldata.Universitas
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException

interface RepositoriAuth {
    /** Sesi tersimpan di DataStore; null jika belum login (REQ-04). */
    val sesi: Flow<SesiPengguna?>

    suspend fun login(email: String, password: String): SesiPengguna
    suspend fun register(data: RegisterRequest): String
    suspend fun daftarUniversitas(q: String? = null): List<Universitas>
    suspend fun logout()
}

class JaringanRepositoriAuth(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) : RepositoriAuth {

    override val sesi: Flow<SesiPengguna?> = tokenManager.sesi

    /** REQ-05..07: login tiga peran, lalu simpan token dan data pengguna termasuk peran. */
    override suspend fun login(email: String, password: String): SesiPengguna {
        val hasil = apiService.login(LoginRequest(email, password))
        val data = hasil.data ?: throw IllegalStateException(hasil.message)
        val sesi = SesiPengguna(
            accessToken = data.accessToken,
            refreshToken = data.refreshToken,
            id = data.user.id,
            nama = data.user.nama,
            nim = data.user.nim,
            email = data.user.email,
            role = data.user.role,
            universitasId = data.user.universitasId,
            universitas = data.user.universitas
        )
        tokenManager.simpanSesi(sesi)
        return sesi
    }

    /** REQ-01..03: akun mahasiswa baru; mengembalikan pesan berhasil dari server. */
    override suspend fun register(data: RegisterRequest): String =
        apiService.register(data).message

    override suspend fun daftarUniversitas(q: String?): List<Universitas> =
        apiService.daftarUniversitas(q).data ?: emptyList()

    /** REQ-10: hapus refresh token di database, lalu token dan data sesi di perangkat. */
    override suspend fun logout() {
        val refreshToken = tokenManager.ambilRefreshToken()
        try {
            if (refreshToken != null) apiService.logout(RefreshRequest(refreshToken))
        } catch (e: IOException) {
            // Server mati: sesi di perangkat tetap dihapus agar pengguna bisa keluar.
        } catch (e: HttpException) {
            // Token sudah tidak berlaku di server: sesi di perangkat tetap dihapus.
        } finally {
            tokenManager.hapusSesi()
        }
    }
}