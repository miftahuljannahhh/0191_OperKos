package com.example.operkos.repositori

import android.content.Context
import android.net.Uri
import com.example.operkos.modeldata.HasilApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

// REQ-FILE-01: foto dari galeri disalin ke penyimpanan internal (filesDir) sebelum diunggah.
// Pratinjau dibaca dari salinan ini, lalu salinan dihapus setelah unggahan berhasil atau form dibatalkan.
class PenyimpanFoto(private val context: Context) {

    private val folder: File
        get() = File(context.filesDir, "operkos_photos").apply { mkdirs() } // UBAH 1: sesuai diagram F8 SRS

    // REQ-BRG-01: hanya JPG atau PNG, maksimal 2 MB
    suspend fun salin(uri: Uri): HasilApi<File> = withContext(Dispatchers.IO) {
        val ekstensi = when (context.contentResolver.getType(uri)) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            else -> return@withContext HasilApi.Gagal("Foto harus berformat JPG atau PNG")
        }
        val tujuan = File(folder, "foto_${System.currentTimeMillis()}.$ekstensi")
        try {
            context.contentResolver.openInputStream(uri)?.use { masuk ->
                tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) }
            } ?: return@withContext HasilApi.Gagal("Foto tidak dapat dibaca")
        } catch (e: IOException) {
            tujuan.delete()
            return@withContext HasilApi.Gagal("Foto tidak dapat disalin")
        }
        if (tujuan.length() > UKURAN_MAKS) {
            tujuan.delete()
            return@withContext HasilApi.Gagal("Ukuran foto maksimal 2 MB")
        }
        HasilApi.Sukses(tujuan)
    }

    fun hapus(file: File?) {
        file?.delete()
    }

    companion object {
        private const val UKURAN_MAKS = 2L * 1024 * 1024
    }
}