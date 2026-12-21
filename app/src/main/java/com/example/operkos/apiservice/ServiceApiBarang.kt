package com.example.operkos.apiservice

import com.example.operkos.modeldata.Barang
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ServiceApiBarang {

    // Katalog: barang Tersedia milik pengguna lain (REQ-BRG-03, REQ-BRG-05)
    @GET("api/barang")
    suspend fun katalog(
        @Query("search") search: String?,
        @Query("kategori_id") kategoriId: Int?
    ): Response<List<Barang>>

    // UBAH 1: Barang Saya memakai GET /api/barang?tipe=saya (tabel endpoint SRS 4.3)
    @GET("api/barang")
    suspend fun barangSaya(
        @Query("tipe") tipe: String,
        @Query("search") search: String?,
        @Query("kategori_id") kategoriId: Int?
    ): Response<List<Barang>>

    @GET("api/barang/{id}")
    suspend fun detail(@Path("id") id: Int): Response<Barang>
}