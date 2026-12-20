package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiKategori
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Kategori
import com.example.operkos.modeldata.KategoriRequest
import com.example.operkos.modeldata.PesanResponse

interface RepositoriKategori {
    suspend fun daftar(kataKunci: String = ""): HasilApi<List<Kategori>>
    suspend fun tambah(nama: String): HasilApi<Kategori>
    suspend fun ubah(id: Int, nama: String): HasilApi<Kategori>
    suspend fun hapus(id: Int): HasilApi<PesanResponse>
}

class JaringanRepositoriKategori(
    private val service: ServiceApiKategori
) : RepositoriKategori {

    override suspend fun daftar(kataKunci: String): HasilApi<List<Kategori>> =
        panggilApi { service.daftar(kataKunci.ifBlank { null }) }

    override suspend fun tambah(nama: String): HasilApi<Kategori> =
        panggilApi { service.tambah(KategoriRequest(nama)) }

    override suspend fun ubah(id: Int, nama: String): HasilApi<Kategori> =
        panggilApi { service.ubah(id, KategoriRequest(nama)) }

    override suspend fun hapus(id: Int): HasilApi<PesanResponse> =
        panggilApi { service.hapus(id) }
}