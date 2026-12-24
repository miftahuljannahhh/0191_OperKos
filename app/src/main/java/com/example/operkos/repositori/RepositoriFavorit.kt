package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiFavorit
import com.example.operkos.modeldata.CatatanFavoritRequest
import com.example.operkos.modeldata.Favorit
import com.example.operkos.modeldata.FavoritRequest
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.TambahFavoritResponse

interface RepositoriFavorit {
    suspend fun daftar(kataKunci: String = ""): HasilApi<List<Favorit>>
    suspend fun tambah(barangId: Int, catatan: String = ""): HasilApi<TambahFavoritResponse>
    suspend fun ubahCatatan(id: Int, catatan: String): HasilApi<PesanResponse>
    suspend fun hapus(id: Int): HasilApi<PesanResponse>
}

class JaringanRepositoriFavorit(
    private val service: ServiceApiFavorit
) : RepositoriFavorit {

    override suspend fun daftar(kataKunci: String): HasilApi<List<Favorit>> =
        panggilApi { service.daftar(kataKunci.ifBlank { null }) }

    override suspend fun tambah(barangId: Int, catatan: String): HasilApi<TambahFavoritResponse> =
        panggilApi { service.tambah(FavoritRequest(barangId, catatan.ifBlank { null })) }

    // Catatan kosong dikirim sebagai null supaya catatan terhapus
    override suspend fun ubahCatatan(id: Int, catatan: String): HasilApi<PesanResponse> =
        panggilApi { service.ubahCatatan(id, CatatanFavoritRequest(catatan.ifBlank { null })) }

    override suspend fun hapus(id: Int): HasilApi<PesanResponse> =
        panggilApi { service.hapus(id) }
}