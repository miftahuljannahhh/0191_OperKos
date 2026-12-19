package com.example.operkos.repositori

import android.content.Context
import com.example.operkos.apiservice.AuthenticatorRefresh
import com.example.operkos.apiservice.InterceptorToken
import com.example.operkos.apiservice.ServiceApiAuth
import com.example.operkos.apiservice.ServiceApiProfil
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Alamat backend. 10.0.2.2 = laptop yang menjalankan emulator (HTTP lokal, SRS 4.4)
const val BASE_URL = "http://10.0.2.2:3000/"

interface ContainerApp {
    val penyimpanToken: PenyimpanToken
    val repositoriAuth: RepositoriAuth
    // TAMBAHAN 1: repositori profil
    val repositoriProfil: RepositoriProfil
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val penyimpanToken = PenyimpanToken(context)

    private val klien: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(InterceptorToken(penyimpanToken))
        .authenticator(AuthenticatorRefresh(penyimpanToken, BASE_URL))
        // BASIC hanya mencatat metode, alamat, dan kode. Ganti ke BODY saat perlu debug.
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(klien)
        .build()

    private val serviceAuth: ServiceApiAuth by lazy { retrofit.create(ServiceApiAuth::class.java) }

    // TAMBAHAN 2: service profil
    private val serviceProfil: ServiceApiProfil by lazy { retrofit.create(ServiceApiProfil::class.java) }

    override val repositoriAuth: RepositoriAuth by lazy {
        JaringanRepositoriAuth(serviceAuth, penyimpanToken)
    }

    // TAMBAHAN 3: repositori profil
    override val repositoriProfil: RepositoriProfil by lazy {
        JaringanRepositoriProfil(serviceProfil)
    }
}