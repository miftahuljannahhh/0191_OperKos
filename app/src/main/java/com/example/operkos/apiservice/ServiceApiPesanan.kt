package com.example.operkos.apiservice

import com.example.operkos.modeldata.Pesanan
import com.example.operkos.modeldata.PesananRequest
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.UbahStatusRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint pesanan sesuai tabel endpoint SRS 4.3
interface ServiceApiPesanan {

    // tipe = "saya" (sebagai pembeli) atau "masuk" (sebagai penjual), REQ-PSN-02 dan REQ-PSN-05
    @GET("api/pesanan")
    suspend fun daftar(
        @Query("tipe") tipe: String,
        @Query("search") search: String?,
        @Query("status") status: String?
    ): Response<List<Pesanan>>

    @POST("api/pesanan")
    suspend fun buat(@Body body: PesananRequest): Response<PesanResponse>

    @GET("api/pesanan/{id}")
    suspend fun detail(@Path("id") id: Int): Response<Pesanan>

    @PATCH("api/pesanan/{id}/status")
    suspend fun ubahStatus(@Path("id") id: Int, @Body body: UbahStatusRequest): Response<PesanResponse>

    @DELETE("api/pesanan/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<PesanResponse>
}