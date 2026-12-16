package com.example.risti.modeldata

import kotlinx.serialization.Serializable

/**
 * Pembungkus seragam semua respons RisTI API:
 *   { "success": true|false, "message": "...", "data": ..., "code": "..." }
 *
 * code hanya ada pada error tertentu, misalnya "token_expired" atau "refresh_invalid".
 */
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val code: String? = null
)