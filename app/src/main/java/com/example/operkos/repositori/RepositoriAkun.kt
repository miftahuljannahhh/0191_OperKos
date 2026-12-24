package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiAkun
import com.example.operkos.modeldata.Akun
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.TambahAkunRequest
import com.example.operkos.modeldata.UbahAkunRequest

interface RepositoriAkun {
    suspend fun daftar(kataKunci: String = ""): HasilApi<List<Akun>>
    suspend fun tambah(data: TambahAkunRequest): HasilApi<Akun>
    suspend fun ubah(id: Int, data: UbahAkunRequest): HasilApi<Akun>
    suspend fun hapus(id: Int): HasilApi<PesanResponse>
}

class JaringanRepositoriAkun(
    private val service: ServiceApiAkun
) : RepositoriAkun {

    override suspend fun daftar(kataKunci: String): HasilApi<List<Akun>> =
        panggilApi { service.daftar(kataKunci.ifBlank { null }) }

    override suspend fun tambah(data: TambahAkunRequest): HasilApi<Akun> =
        panggilApi { service.tambah(data) }

    override suspend fun ubah(id: Int, data: UbahAkunRequest): HasilApi<Akun> =
        panggilApi { service.ubah(id, data) }

    override suspend fun hapus(id: Int): HasilApi<PesanResponse> =
        panggilApi { service.hapus(id) }
}