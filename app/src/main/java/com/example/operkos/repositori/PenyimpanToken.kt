package com.example.operkos.repositori

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.operkos.modeldata.Pengguna
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStoreSesi by preferencesDataStore(name = "sesi_operkos")

// Menyimpan token JWT dan data ringkas pengguna di DataStore (SRS: token di DataStore)
class PenyimpanToken(private val context: Context) {

    private object Kunci {
        val ACCESS = stringPreferencesKey("access_token")
        val REFRESH = stringPreferencesKey("refresh_token")
        val ID = intPreferencesKey("id_pengguna")
        val NAMA = stringPreferencesKey("nama_pengguna")
        val ROLE = stringPreferencesKey("role_pengguna")
    }

    val accessToken: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.ACCESS] }
    val role: Flow<String?> = context.dataStoreSesi.data.map { it[Kunci.ROLE] }

    suspend fun ambilAccessToken(): String? = context.dataStoreSesi.data.first()[Kunci.ACCESS]
    suspend fun ambilRefreshToken(): String? = context.dataStoreSesi.data.first()[Kunci.REFRESH]

    // TAMBAHAN 1: id pengguna yang sedang masuk, misalnya untuk menyembunyikan
    // tombol Pesan pada barang milik sendiri (REQ-BRG-04)
    suspend fun ambilIdPengguna(): Int? = context.dataStoreSesi.data.first()[Kunci.ID]

    // Dipanggil setelah login berhasil
    suspend fun simpanSesi(accessToken: String, refreshToken: String, pengguna: Pengguna) {
        context.dataStoreSesi.edit {
            it[Kunci.ACCESS] = accessToken
            it[Kunci.REFRESH] = refreshToken
            it[Kunci.ID] = pengguna.id
            it[Kunci.NAMA] = pengguna.nama
            it[Kunci.ROLE] = pengguna.role
        }
    }

    // Dipanggil setelah refresh token berhasil (token lama sudah tidak berlaku)
    suspend fun simpanToken(accessToken: String, refreshToken: String) {
        context.dataStoreSesi.edit {
            it[Kunci.ACCESS] = accessToken
            it[Kunci.REFRESH] = refreshToken
        }
    }

    // Dipanggil saat logout atau sesi habis
    suspend fun hapusSesi() {
        context.dataStoreSesi.edit { it.clear() }
    }
}