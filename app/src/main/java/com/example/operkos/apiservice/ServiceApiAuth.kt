package com.example.operkos.apiservice

import com.example.operkos.modeldata.LoginRequest
import com.example.operkos.modeldata.LoginResponse
import com.example.operkos.modeldata.LogoutRequest
import com.example.operkos.modeldata.Pengguna
import com.example.operkos.modeldata.PesanResponse
import com.example.operkos.modeldata.RefreshRequest
import com.example.operkos.modeldata.RegisterRequest
import com.example.operkos.modeldata.RegisterResponse
import com.example.operkos.modeldata.TokenResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ServiceApiAuth {

    @POST("api/auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<LoginResponse>

    @POST("api/auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<TokenResponse>

    @POST("api/auth/logout")
    suspend fun logout(@Body body: LogoutRequest): Response<PesanResponse>

    @GET("api/auth/me")
    suspend fun me(): Response<Pengguna>
}