package com.example.risti.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** Satu file DataStore untuk seluruh aplikasi: data/data/com.example.risti/files/datastore/sesi_risti.preferences_pb */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "sesi_risti")

/**
 * Data sesi yang disimpan setelah login (REQ-07).
 * role berisi "mahasiswa", "reviewer", atau "admin" dan menentukan halaman awal (REQ-04).
 */
data class SesiPengguna(
    val accessToken: String,
    val refreshToken: String,
    val id: Int,
    val nama: String,
    val nim: String?,
    val email: String,
    val role: String,
    val universitasId: Int?,
    val universitas: String?
)

/**
 * Penyimpanan token dan data pengguna di DataStore Preferences (SRS 2.5, 4.3).
 * Dipakai oleh RepositoriAuth, AuthInterceptor, dan TokenAuthenticator.
 */
class TokenManager(private val context: Context) {

    private object Kunci {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val ID = intPreferencesKey("id")
        val NAMA = stringPreferencesKey("nama")
        val NIM = stringPreferencesKey("nim")
        val EMAIL = stringPreferencesKey("email")
        val ROLE = stringPreferencesKey("role")
        val UNIVERSITAS_ID = intPreferencesKey("universitas_id")
        val UNIVERSITAS = stringPreferencesKey("universitas")
    }

    /** Sesi yang sedang tersimpan; null jika belum login atau sudah keluar. */
    val sesi: Flow<SesiPengguna?> = context.dataStore.data.map { p ->
        val accessToken = p[Kunci.ACCESS_TOKEN] ?: return@map null
        SesiPengguna(
            accessToken = accessToken,
            refreshToken = p[Kunci.REFRESH_TOKEN] ?: "",
            id = p[Kunci.ID] ?: 0,
            nama = p[Kunci.NAMA] ?: "",
            nim = p[Kunci.NIM],
            email = p[Kunci.EMAIL] ?: "",
            role = p[Kunci.ROLE] ?: "",
            universitasId = p[Kunci.UNIVERSITAS_ID],
            universitas = p[Kunci.UNIVERSITAS]
        )
    }

    /** Menyimpan seluruh sesi setelah login berhasil (REQ-07). */
    suspend fun simpanSesi(sesi: SesiPengguna) {
        context.dataStore.edit { p ->
            p[Kunci.ACCESS_TOKEN] = sesi.accessToken
            p[Kunci.REFRESH_TOKEN] = sesi.refreshToken
            p[Kunci.ID] = sesi.id
            p[Kunci.NAMA] = sesi.nama
            p[Kunci.EMAIL] = sesi.email
            p[Kunci.ROLE] = sesi.role
            // Admin dan reviewer tidak punya NIM; admin juga tidak punya universitas.
            if (sesi.nim != null) p[Kunci.NIM] = sesi.nim else p.remove(Kunci.NIM)
            if (sesi.universitasId != null) p[Kunci.UNIVERSITAS_ID] = sesi.universitasId else p.remove(Kunci.UNIVERSITAS_ID)
            if (sesi.universitas != null) p[Kunci.UNIVERSITAS] = sesi.universitas else p.remove(Kunci.UNIVERSITAS)
        }
    }

    /** Mengganti access token setelah /auth/refresh berhasil (REQ-08). */
    suspend fun perbaruiAccessToken(accessToken: String) {
        context.dataStore.edit { it[Kunci.ACCESS_TOKEN] = accessToken }
    }

    suspend fun ambilAccessToken(): String? = context.dataStore.data.first()[Kunci.ACCESS_TOKEN]

    suspend fun ambilRefreshToken(): String? = context.dataStore.data.first()[Kunci.REFRESH_TOKEN]

    /** Menghapus seluruh sesi di perangkat saat Keluar atau refresh token ditolak (REQ-09, REQ-10). */
    suspend fun hapusSesi() {
        context.dataStore.edit { it.clear() }
    }
}