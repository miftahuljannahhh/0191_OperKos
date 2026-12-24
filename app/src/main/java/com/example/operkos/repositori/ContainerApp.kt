package com.example.operkos.repositori

import android.content.Context
import com.example.operkos.apiservice.AuthenticatorRefresh
import com.example.operkos.apiservice.InterceptorToken
import com.example.operkos.apiservice.ServiceApiAuth
// TAMBAHAN 21: service kelola pengguna
import com.example.operkos.apiservice.ServiceApiAkun
import com.example.operkos.apiservice.ServiceApiBarang
// TAMBAHAN 17: service favorit
import com.example.operkos.apiservice.ServiceApiFavorit
import com.example.operkos.apiservice.ServiceApiKategori
import com.example.operkos.apiservice.ServiceApiPesanan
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
    val repositoriProfil: RepositoriProfil
    val repositoriKategori: RepositoriKategori
    val repositoriBarang: RepositoriBarang
    val penyimpanFoto: PenyimpanFoto
    val repositoriPesanan: RepositoriPesanan
    // TAMBAHAN 15: ekspor riwayat pesanan ke CSV (REQ-FILE-02)
    val eksporRiwayat: EksporRiwayat
    // TAMBAHAN 18: data favorit (SRS 3.6)
    val repositoriFavorit: RepositoriFavorit
    // TAMBAHAN 22: kelola pengguna untuk Admin (SRS 3.7)
    val repositoriAkun: RepositoriAkun
}

class DefaultContainerApp(context: Context) : ContainerApp {

    override val penyimpanToken = PenyimpanToken(context)

    override val penyimpanFoto = PenyimpanFoto(context)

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
    private val serviceProfil: ServiceApiProfil by lazy { retrofit.create(ServiceApiProfil::class.java) }
    private val serviceKategori: ServiceApiKategori by lazy { retrofit.create(ServiceApiKategori::class.java) }
    private val serviceBarang: ServiceApiBarang by lazy { retrofit.create(ServiceApiBarang::class.java) }
    private val servicePesanan: ServiceApiPesanan by lazy { retrofit.create(ServiceApiPesanan::class.java) }
    // TAMBAHAN 19: service favorit
    private val serviceFavorit: ServiceApiFavorit by lazy { retrofit.create(ServiceApiFavorit::class.java) }
    // TAMBAHAN 23: service kelola pengguna
    private val serviceAkun: ServiceApiAkun by lazy { retrofit.create(ServiceApiAkun::class.java) }

    override val repositoriAuth: RepositoriAuth by lazy {
        JaringanRepositoriAuth(serviceAuth, penyimpanToken)
    }

    override val repositoriProfil: RepositoriProfil by lazy {
        JaringanRepositoriProfil(serviceProfil)
    }

    override val repositoriKategori: RepositoriKategori by lazy {
        JaringanRepositoriKategori(serviceKategori)
    }

    override val repositoriBarang: RepositoriBarang by lazy {
        JaringanRepositoriBarang(serviceBarang)
    }

    override val repositoriPesanan: RepositoriPesanan by lazy {
        JaringanRepositoriPesanan(servicePesanan)
    }

    // TAMBAHAN 16: ekspor riwayat memakai penyimpanan internal (filesDir)
    override val eksporRiwayat: EksporRiwayat = EksporRiwayat(context, repositoriPesanan)

    // TAMBAHAN 20: repositori favorit
    override val repositoriFavorit: RepositoriFavorit by lazy {
        JaringanRepositoriFavorit(serviceFavorit)
    }

    // TAMBAHAN 24: repositori kelola pengguna
    override val repositoriAkun: RepositoriAkun by lazy {
        JaringanRepositoriAkun(serviceAkun)
    }
}