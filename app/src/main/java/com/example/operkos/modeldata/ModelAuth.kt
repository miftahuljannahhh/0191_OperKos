package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

// ===== Permintaan ke server =====
data class RegisterRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    val refreshToken: String
)

data class LogoutRequest(
    val refreshToken: String
)

// ===== Respons dari server =====
data class RegisterResponse(
    val pesan: String,
    val user: Pengguna
)

data class LoginResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: Pengguna
)

data class TokenResponse(
    val accessToken: String,
    val refreshToken: String
)

data class PesanResponse(
    val pesan: String
)

// Bentuk galat dari server, misalnya {"pesan": "...", "errors": {"email": "..."}}
data class ErrorResponse(
    val pesan: String? = null,
    val errors: Map<String, String>? = null
)