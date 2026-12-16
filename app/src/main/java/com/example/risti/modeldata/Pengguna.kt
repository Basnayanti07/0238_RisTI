package com.example.risti.modeldata

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Data akun dari server (REQ-07). nim null untuk admin dan reviewer; universitas null untuk admin. */
@Serializable
data class Pengguna(
    val id: Int,
    val nama: String,
    val nim: String? = null,
    val email: String,
    val role: String,
    @SerialName("universitas_id") val universitasId: Int? = null,
    val universitas: String? = null
)

/** Body POST /auth/login (REQ-05). */
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

/** Body POST /auth/register (REQ-01). */
@Serializable
data class RegisterRequest(
    val nama: String,
    val nim: String,
    @SerialName("universitas_id") val universitasId: Int,
    val email: String,
    val password: String
)

/** Isi data pada respons login berhasil (REQ-07). */
@Serializable
data class LoginData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Int,
    val user: Pengguna
)

/** Body POST /auth/refresh dan /auth/logout. */
@Serializable
data class RefreshRequest(
    @SerialName("refresh_token") val refreshToken: String
)

/** Isi data pada respons /auth/refresh berhasil (REQ-08). */
@Serializable
data class RefreshData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("token_type") val tokenType: String,
    @SerialName("expires_in") val expiresIn: Int
)