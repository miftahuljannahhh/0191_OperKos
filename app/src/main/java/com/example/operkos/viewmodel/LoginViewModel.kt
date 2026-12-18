package com.example.operkos.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.repositori.RepositoriAuth
import kotlinx.coroutines.launch

data class UiLogin(
    val email: String = "",
    val password: String = "",
    val errorEmail: String? = null,
    val errorPassword: String? = null,
    val pesanGagal: String? = null,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false
)

class LoginViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    var uiState by mutableStateOf(UiLogin())
        private set

    fun ubahEmail(nilai: String) {
        uiState = uiState.copy(email = nilai, errorEmail = null, pesanGagal = null)
    }

    fun ubahPassword(nilai: String) {
        uiState = uiState.copy(password = nilai, errorPassword = null, pesanGagal = null)
    }

    // REQ-AUTH-02: login dengan email dan password
    fun login() {
        val email = uiState.email.trim()
        val password = uiState.password

        val errorEmail = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
        val errorPassword = if (password.isBlank()) "Password wajib diisi" else null

        if (errorEmail != null || errorPassword != null) {
            uiState = uiState.copy(errorEmail = errorEmail, errorPassword = errorPassword)
            return
        }

        uiState = uiState.copy(sedangMemuat = true, pesanGagal = null)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriAuth.login(email, password)) {
                is HasilApi.Sukses -> uiState.copy(sedangMemuat = false, berhasil = true)
                // Pesan dari server, misalnya "Email atau password salah" atau "Akun dinonaktifkan"
                is HasilApi.Gagal -> uiState.copy(sedangMemuat = false, pesanGagal = hasil.pesan)
            }
        }
    }
}