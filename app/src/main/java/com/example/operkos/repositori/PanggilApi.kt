package com.example.operkos.repositori

import com.example.operkos.modeldata.ErrorResponse
import com.example.operkos.modeldata.HasilApi
import com.google.gson.Gson
import retrofit2.Response
import java.io.IOException
// TAMBAHAN 1: pembatalan coroutine tidak dianggap galat
import kotlin.coroutines.cancellation.CancellationException

// Membungkus pemanggilan Retrofit supaya galat jaringan dan galat server
// (misalnya 400 dengan "errors" per kolom) ditangani di satu tempat.
suspend fun <T> panggilApi(blok: suspend () -> Response<T>): HasilApi<T> {
    return try {
        val respons = blok()
        if (respons.isSuccessful) {
            val isi = respons.body()
            if (isi != null) HasilApi.Sukses(isi)
            else HasilApi.Gagal("Respons server kosong", kode = respons.code())
        } else {
            val galat = try {
                Gson().fromJson(respons.errorBody()?.string(), ErrorResponse::class.java)
            } catch (e: Exception) {
                null
            }
            HasilApi.Gagal(
                pesan = galat?.pesan ?: "Terjadi kesalahan (${respons.code()})",
                errors = galat?.errors ?: emptyMap(),
                kode = respons.code()
            )
        }
    } catch (e: CancellationException) {
        throw e // TAMBAHAN 2: misalnya halaman ditutup saat data masih dimuat
    } catch (e: IOException) {
        HasilApi.Gagal("Tidak dapat terhubung ke server. Periksa koneksi Anda.")
    } catch (e: Exception) {
        // TAMBAHAN 3: SRS 5.2, data dari server yang tidak sesuai format tidak membuat aplikasi tertutup
        HasilApi.Gagal("Terjadi kesalahan saat memproses data dari server.")
    }
}