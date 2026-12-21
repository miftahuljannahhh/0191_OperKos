package com.example.operkos.repositori

import com.example.operkos.apiservice.ServiceApiBarang
import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.DataBarang
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.PesanResponse
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

interface RepositoriBarang {
    suspend fun katalog(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>>
    suspend fun barangSaya(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>>
    suspend fun detail(id: Int): HasilApi<Barang>
    // TAMBAHAN 1: tambah, ubah, dan hapus barang
    suspend fun tambah(data: DataBarang, foto: File): HasilApi<PesanResponse>
    suspend fun ubah(id: Int, data: DataBarang, foto: File?): HasilApi<PesanResponse>
    suspend fun hapus(id: Int): HasilApi<PesanResponse>
}

class JaringanRepositoriBarang(
    private val service: ServiceApiBarang
) : RepositoriBarang {

    override suspend fun katalog(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>> =
        panggilApi { service.katalog(kataKunci.ifBlank { null }, kategoriId) }

    // UBAH 1: kirim tipe=saya
    override suspend fun barangSaya(kataKunci: String, kategoriId: Int?): HasilApi<List<Barang>> =
        panggilApi { service.barangSaya("saya", kataKunci.ifBlank { null }, kategoriId) }

    override suspend fun detail(id: Int): HasilApi<Barang> =
        panggilApi { service.detail(id) }

    // TAMBAHAN 2: kirim data dan foto sebagai multipart/form-data
    override suspend fun tambah(data: DataBarang, foto: File): HasilApi<PesanResponse> =
        panggilApi {
            service.tambah(
                judul = teks(data.judul),
                harga = teks(data.harga),
                kategoriId = teks(data.kategoriId.toString()),
                kondisi = teks(data.kondisi),
                deskripsi = teks(data.deskripsi),
                foto = bagianFoto(foto)
            )
        }

    override suspend fun ubah(id: Int, data: DataBarang, foto: File?): HasilApi<PesanResponse> =
        panggilApi {
            service.ubah(
                id = id,
                judul = teks(data.judul),
                harga = teks(data.harga),
                kategoriId = teks(data.kategoriId.toString()),
                kondisi = teks(data.kondisi),
                deskripsi = teks(data.deskripsi),
                foto = foto?.let { bagianFoto(it) }
            )
        }

    override suspend fun hapus(id: Int): HasilApi<PesanResponse> =
        panggilApi { service.hapus(id) }

    private fun teks(nilai: String): RequestBody =
        nilai.toRequestBody("text/plain".toMediaType())

    // Nama field "foto" sama dengan upload.single('foto') di backend
    private fun bagianFoto(file: File): MultipartBody.Part {
        val jenis = if (file.extension.equals("png", ignoreCase = true)) "image/png" else "image/jpeg"
        return MultipartBody.Part.createFormData("foto", file.name, file.asRequestBody(jenis.toMediaType()))
    }
}