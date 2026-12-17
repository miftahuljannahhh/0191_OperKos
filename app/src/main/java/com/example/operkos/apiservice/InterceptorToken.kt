package com.example.operkos.apiservice

import com.example.operkos.repositori.PenyimpanToken
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Menempelkan access token ke setiap permintaan: Authorization: Bearer <token>
class InterceptorToken(private val penyimpan: PenyimpanToken) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { penyimpan.ambilAccessToken() }
        val permintaan = if (token != null) {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            chain.request()
        }
        return chain.proceed(permintaan)
    }
}