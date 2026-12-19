package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiProfil
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Pengguna
import com.example.operkos.modeldata.ProfilRequest

interface RepositoriProfil {
    suspend fun ambilProfil(): HasilApi<Pengguna>
    suspend fun ubahProfil(nama: String, noHp: String): HasilApi<Pengguna>
}

class JaringanRepositoriProfil(
    private val service: ServiceApiProfil
) : RepositoriProfil {

    override suspend fun ambilProfil(): HasilApi<Pengguna> =
        panggilApi { service.ambilProfil() }

    override suspend fun ubahProfil(nama: String, noHp: String): HasilApi<Pengguna> =
        panggilApi { service.ubahProfil(ProfilRequest(nama, noHp)) }
}