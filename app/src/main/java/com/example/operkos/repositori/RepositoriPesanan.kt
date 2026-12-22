package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiPesanan
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Pesanan
import com.example.operkos.modeldata.PesananRequest
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.UbahStatusRequest

interface RepositoriPesanan {
    suspend fun daftar(tipe: String, kataKunci: String, status: String?): HasilApi<List<Pesanan>>
    suspend fun buat(barangId: Int, catatan: String): HasilApi<PesanResponse>
    suspend fun detail(id: Int): HasilApi<Pesanan>
    suspend fun ubahStatus(id: Int, status: String): HasilApi<PesanResponse>
    suspend fun hapus(id: Int): HasilApi<PesanResponse>
}

class JaringanRepositoriPesanan(
    private val service: ServiceApiPesanan
) : RepositoriPesanan {

    override suspend fun daftar(tipe: String, kataKunci: String, status: String?): HasilApi<List<Pesanan>> =
        panggilApi { service.daftar(tipe, kataKunci.ifBlank { null }, status) }

    override suspend fun buat(barangId: Int, catatan: String): HasilApi<PesanResponse> =
        panggilApi { service.buat(PesananRequest(barangId, catatan.ifBlank { null })) }

    override suspend fun detail(id: Int): HasilApi<Pesanan> =
        panggilApi { service.detail(id) }

    override suspend fun ubahStatus(id: Int, status: String): HasilApi<PesanResponse> =
        panggilApi { service.ubahStatus(id, UbahStatusRequest(status)) }

    override suspend fun hapus(id: Int): HasilApi<PesanResponse> =
        panggilApi { service.hapus(id) }
}