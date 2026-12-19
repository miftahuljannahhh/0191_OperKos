package com.example.operkos.apiservice

import com.example.operkos.modeldata.Pengguna
import com.example.operkos.modeldata.ProfilRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT

interface ServiceApiProfil {

    @GET("api/profil")
    suspend fun ambilProfil(): Response<Pengguna>

    @PUT("api/profil")
    suspend fun ubahProfil(@Body body: ProfilRequest): Response<Pengguna>
}