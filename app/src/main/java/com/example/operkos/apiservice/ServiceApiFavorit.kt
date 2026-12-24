package com.example.operkos.apiservice

import com.example.operkos.modeldata.CatatanFavoritRequest
import com.example.operkos.modeldata.Favorit
import com.example.operkos.modeldata.FavoritRequest
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.TambahFavoritResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint favorit sesuai tabel endpoint SRS 4.3 (khusus Client)
interface ServiceApiFavorit {

    // REQ-FAV-04: cari berdasarkan judul barang atau isi catatan
    @GET("api/favorit")
    suspend fun daftar(@Query("search") search: String?): Response<List<Favorit>>

    @POST("api/favorit")
    suspend fun tambah(@Body body: FavoritRequest): Response<TambahFavoritResponse>

    @PUT("api/favorit/{id}")
    suspend fun ubahCatatan(@Path("id") id: Int, @Body body: CatatanFavoritRequest): Response<PesanResponse>

    @DELETE("api/favorit/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<PesanResponse>
}