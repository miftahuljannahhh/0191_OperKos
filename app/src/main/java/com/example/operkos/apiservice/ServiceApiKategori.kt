package com.example.operkos.apiservice

import com.example.operkos.modeldata.Kategori
import com.example.operkos.modeldata.KategoriRequest
import com.example.operkos.modeldata.PesanResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiKategori {

    @GET("api/kategori")
    suspend fun daftar(@Query("search") search: String?): Response<List<Kategori>>

    @POST("api/kategori")
    suspend fun tambah(@Body body: KategoriRequest): Response<Kategori>

    @PUT("api/kategori/{id}")
    suspend fun ubah(@Path("id") id: Int, @Body body: KategoriRequest): Response<Kategori>

    @DELETE("api/kategori/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<PesanResponse>
}