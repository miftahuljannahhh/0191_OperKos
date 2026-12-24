package com.example.operkos.apiservice

import com.example.operkos.modeldata.Akun
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.TambahAkunRequest
import com.example.operkos.modeldata.UbahAkunRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint kelola pengguna sesuai tabel endpoint SRS 4.3 (khusus Admin)
interface ServiceApiAkun {

    // REQ-USR-06: cari berdasarkan nama atau email
    @GET("api/users")
    suspend fun daftar(@Query("search") search: String?): Response<List<Akun>>

    @POST("api/users")
    suspend fun tambah(@Body body: TambahAkunRequest): Response<Akun>

    @PUT("api/users/{id}")
    suspend fun ubah(@Path("id") id: Int, @Body body: UbahAkunRequest): Response<Akun>

    @DELETE("api/users/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<PesanResponse>
}