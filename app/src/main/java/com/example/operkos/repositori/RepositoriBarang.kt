package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiBarang
import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.HasilApi

interface RepositoriBarang {
    suspend fun katalog(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>>
    suspend fun barangSaya(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>>
    suspend fun detail(id: Int): HasilApi<Barang>
}

class JaringanRepositoriBarang(
    private val service: ServiceApiBarang
) : RepositoriBarang {

    override suspend fun katalog(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>> =
        panggilApi { service.katalog(kataKunci.ifBlank { null }, kategoriId) }

    // UBAH 1: kirim tipe=saya
    override suspend fun barangSaya(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>> =
        panggilApi { service.barangSaya("saya", kataKunci.ifBlank { null }, kategoriId) }

    override suspend fun detail(id: Int): HasilApi<Barang> =
        panggilApi { service.detail(id) }
}