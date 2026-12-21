package com.example.operkos.apiservice

import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.PesanResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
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

    // TAMBAHAN 1: tambah barang dengan foto (multipart, field "foto")
    @Multipart
    @POST("api/barang")
    suspend fun tambah(
        @Part("judul") judul: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("kondisi") kondisi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part
    ): Response<PesanResponse>

    // TAMBAHAN 2: ubah barang. Foto boleh tidak dikirim (memakai foto lama).
    @Multipart
    @PUT("api/barang/{id}")
    suspend fun ubah(
        @Path("id") id: Int,
        @Part("judul") judul: RequestBody,
        @Part("harga") harga: RequestBody,
        @Part("kategori_id") kategoriId: RequestBody,
        @Part("kondisi") kondisi: RequestBody,
        @Part("deskripsi") deskripsi: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<PesanResponse>

    // TAMBAHAN 3: hapus barang
    @DELETE("api/barang/{id}")
    suspend fun hapus(@Path("id") id: Int): Response<PesanResponse>
}