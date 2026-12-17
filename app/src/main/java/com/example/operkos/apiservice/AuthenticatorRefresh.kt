package com.example.operkos.apiservice

import com.example.operkos.modeldata.RefreshRequest
import com.example.operkos.modeldata.TokenResponse
import com.example.operkos.repositori.PenyimpanToken
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

// Dipanggil OkHttp otomatis saat server membalas 401 (access token kedaluwarsa).
// Meminta token baru ke /api/auth/refresh, lalu mengulang permintaan semula.
class AuthenticatorRefresh(
    private val penyimpan: PenyimpanToken,
    private val baseUrl: String
) : Authenticator {

    private val klienPolos = OkHttpClient()
    private val gson = Gson()

    private sealed interface HasilRefresh {
        data class Berhasil(val token: TokenResponse) : HasilRefresh
        data object Ditolak : HasilRefresh      // server menolak: sesi memang habis
        data object GagalJaringan : HasilRefresh // tidak ada koneksi: sesi jangan dihapus
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        val permintaan = response.request
        val path = permintaan.url.encodedPath

        // Tidak ada token terkirim, atau ini endpoint autentikasi: jangan coba refresh
        val tokenDipakai = permintaan.header("Authorization")?.removePrefix("Bearer ") ?: return null
        if (path.endsWith("/login") || path.endsWith("/register") || path.endsWith("/refresh")) return null

        // Sudah pernah diulang: berhenti supaya tidak berputar terus
        if (jumlahPercobaan(response) >= 2) return null

        synchronized(this) {
            // Bisa jadi permintaan lain sudah memperbarui token lebih dulu
            val tokenTerbaru = runBlocking { penyimpan.ambilAccessToken() }
            if (tokenTerbaru != null && tokenTerbaru != tokenDipakai) {
                return permintaan.newBuilder()
                    .header("Authorization", "Bearer $tokenTerbaru")
                    .build()
            }

            val refresh = runBlocking { penyimpan.ambilRefreshToken() } ?: return null

            when (val hasil = mintaTokenBaru(refresh)) {
                is HasilRefresh.Berhasil -> {
                    runBlocking { penyimpan.simpanToken(hasil.token.accessToken, hasil.token.refreshToken) }
                    return permintaan.newBuilder()
                        .header("Authorization", "Bearer ${hasil.token.accessToken}")
                        .build()
                }
                HasilRefresh.Ditolak -> {
                    runBlocking { penyimpan.hapusSesi() }
                    return null
                }
                HasilRefresh.GagalJaringan -> return null
            }
        }
    }

    private fun mintaTokenBaru(refreshToken: String): HasilRefresh {
        val isi = gson.toJson(RefreshRequest(refreshToken))
            .toRequestBody("application/json".toMediaType())
        val permintaan = Request.Builder()
            .url(baseUrl + "api/auth/refresh")
            .post(isi)
            .build()
        return try {
            klienPolos.newCall(permintaan).execute().use { r ->
                if (r.isSuccessful) {
                    val token = gson.fromJson(r.body?.string(), TokenResponse::class.java)
                    if (token != null) HasilRefresh.Berhasil(token) else HasilRefresh.Ditolak
                } else {
                    HasilRefresh.Ditolak
                }
            }
        } catch (e: IOException) {
            HasilRefresh.GagalJaringan
        }
    }

    private fun jumlahPercobaan(response: Response): Int {
        var jumlah = 1
        var sebelumnya = response.priorResponse
        while (sebelumnya != null) {
            jumlah++
            sebelumnya = sebelumnya.priorResponse
        }
        return jumlah
    }
}