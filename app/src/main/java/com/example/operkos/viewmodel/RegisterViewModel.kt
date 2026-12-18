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

// Kunci galat sama dengan nama kolom dari backend: nama, email, no_hp, password, konfirmasi_password
data class UiRegister(
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
    val konfirmasiPassword: String = "",
    val errors: Map<String, String> = emptyMap(),
    val pesanGagal: String? = null,
    val sedangMemuat: Boolean = false,
    val berhasil: Boolean = false
)

class RegisterViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    var uiState by mutableStateOf(UiRegister())
        private set

    fun ubahNama(nilai: String) {
        uiState = uiState.copy(nama = nilai, errors = uiState.errors - "nama", pesanGagal = null)
    }

    fun ubahEmail(nilai: String) {
        uiState = uiState.copy(email = nilai, errors = uiState.errors - "email", pesanGagal = null)
    }

    fun ubahNoHp(nilai: String) {
        uiState = uiState.copy(noHp = nilai, errors = uiState.errors - "no_hp", pesanGagal = null)
    }

    fun ubahPassword(nilai: String) {
        uiState = uiState.copy(password = nilai, errors = uiState.errors - "password", pesanGagal = null)
    }

    fun ubahKonfirmasiPassword(nilai: String) {
        uiState = uiState.copy(
            konfirmasiPassword = nilai,
            errors = uiState.errors - "konfirmasi_password",
            pesanGagal = null
        )
    }

    // REQ-AUTH-01: semua wajib, email valid, no HP 10-15 digit, password minimal 8 karakter
    private fun validasi(u: UiRegister): Map<String, String> {
        val e = mutableMapOf<String, String>()
        val nama = u.nama.trim()
        val email = u.email.trim()
        val noHp = u.noHp.trim()

        when {
            nama.isBlank() -> e["nama"] = "Nama wajib diisi"
            nama.length > 100 -> e["nama"] = "Nama maksimal 100 karakter"
        }
        when {
            email.isBlank() -> e["email"] = "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> e["email"] = "Format email tidak valid"
        }
        when {
            noHp.isBlank() -> e["no_hp"] = "Nomor HP wajib diisi"
            !Regex("^\\d{10,15}$").matches(noHp) -> e["no_hp"] = "Nomor HP harus berupa angka 10-15 digit"
        }
        when {
            u.password.isBlank() -> e["password"] = "Password wajib diisi"
            u.password.length < 8 -> e["password"] = "Password minimal 8 karakter"
        }
        when {
            u.konfirmasiPassword.isBlank() -> e["konfirmasi_password"] = "Konfirmasi password wajib diisi"
            u.konfirmasiPassword != u.password -> e["konfirmasi_password"] = "Konfirmasi password tidak sama"
        }
        return e
    }

    fun register() {
        val u = uiState
        val errors = validasi(u)
        if (errors.isNotEmpty()) {
            uiState = u.copy(errors = errors)
            return
        }

        uiState = u.copy(sedangMemuat = true, pesanGagal = null)
        viewModelScope.launch {
            val hasil = repositoriAuth.register(
                nama = u.nama.trim(),
                email = u.email.trim(),
                noHp = u.noHp.trim(),
                password = u.password,
                konfirmasiPassword = u.konfirmasiPassword
            )
            uiState = when (hasil) {
                is HasilApi.Sukses -> uiState.copy(sedangMemuat = false, berhasil = true)
                // Galat per kolom dari server (misalnya "Email sudah terdaftar") ditampilkan di kolomnya
                is HasilApi.Gagal -> uiState.copy(
                    sedangMemuat = false,
                    errors = hasil.errors,
                    pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null
                )
            }
        }
    }
}