package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiAuth
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.LoginRequest
import com.example.operkos.modeldata.LogoutRequest
import com.example.operkos.modeldata.Pengguna
import com.example.operkos.modeldata.RegisterRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface RepositoriAuth {
    val role: Flow<String?>
    val sudahMasuk: Flow<Boolean>

    suspend fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasiPassword: String
    ): HasilApi<Pengguna>

    suspend fun login(email: String, password: String): HasilApi<Pengguna>

    suspend fun logout()
}

class JaringanRepositoriAuth(
    private val service: ServiceApiAuth,
    private val penyimpan: PenyimpanToken
) : RepositoriAuth {

    override val role: Flow<String?> = penyimpan.role
    override val sudahMasuk: Flow<Boolean> = penyimpan.accessToken.map { it != null }

    override suspend fun register(
        nama: String,
        email: String,
        noHp: String,
        password: String,
        konfirmasiPassword: String
    ): HasilApi<Pengguna> {
        val hasil = panggilApi {
            service.register(RegisterRequest(nama, email, noHp, password, konfirmasiPassword))
        }
        return when (hasil) {
            is HasilApi.Sukses -> HasilApi.Sukses(hasil.data.user)
            is HasilApi.Gagal -> hasil
        }
    }

    override suspend fun login(email: String, password: String): HasilApi<Pengguna> {
        val hasil = panggilApi { service.login(LoginRequest(email, password)) }
        return when (hasil) {
            is HasilApi.Sukses -> {
                val data = hasil.data
                penyimpan.simpanSesi(data.accessToken, data.refreshToken, data.user)
                HasilApi.Sukses(data.user)
            }
            is HasilApi.Gagal -> hasil
        }
    }

    override suspend fun logout() {
        val refresh = penyimpan.ambilRefreshToken()
        if (refresh != null) {
            try {
                service.logout(LogoutRequest(refresh))
            } catch (e: Exception) {
                // Tetap keluar di sisi aplikasi walau server tidak terjangkau
            }
        }
        penyimpan.hapusSesi()
    }
}