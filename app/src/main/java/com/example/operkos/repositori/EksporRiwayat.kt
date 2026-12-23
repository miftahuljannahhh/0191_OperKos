package com.example.operkos.repositori

import android.content.Context
import com.example.operkos.modeldata.HasilApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Hasil ekspor: nama file dan isinya (dibaca kembali dari file)
data class HasilEkspor(
    val namaFile: String,
    val isi: String
)

// REQ-FILE-02 dan REQ-FILE-03: ekspor seluruh pesanan pengguna ke file CSV
// di penyimpanan internal, lalu file dibaca kembali untuk ditampilkan.
class EksporRiwayat(
    private val context: Context,
    private val repositoriPesanan: RepositoriPesanan
) {

    suspend fun ekspor(): HasilApi<HasilEkspor> {
        // Seluruh pesanan pengguna: sebagai pembeli (saya) dan sebagai penjual (masuk)
        val sebagaiPembeli = when (val hasil = repositoriPesanan.daftar("saya", "", null)) {
            is HasilApi.Sukses -> hasil.data
            is HasilApi.Gagal -> return hasil
        }
        val sebagaiPenjual = when (val hasil = repositoriPesanan.daftar("masuk", "", null)) {
            is HasilApi.Sukses -> hasil.data
            is HasilApi.Gagal -> return hasil
        }

        val semua = (sebagaiPembeli.map { it to "Pembeli" } + sebagaiPenjual.map { it to "Penjual" })
            .sortedByDescending { it.first.tanggal }

        if (semua.isEmpty()) {
            return HasilApi.Gagal("Belum ada pesanan untuk diekspor")
        }

        return withContext(Dispatchers.IO) {
            try {
                val waktu = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
                val file = File(context.filesDir, "riwayat_pesanan_$waktu.csv")

                val isiCsv = buildString {
                    // Kolom sesuai REQ-FILE-02 (tanpa nomor HP)
                    appendLine("id,nama barang,peran,pihak lawan,tanggal,status,catatan")
                    for ((pesanan, peran) in semua) {
                        val pihakLawan = if (peran == "Pembeli") pesanan.penjual else pesanan.pembeli
                        val kolom = listOf(
                            pesanan.id.toString(),
                            pesanan.judul,
                            peran,
                            pihakLawan,
                            tanggalCsv(pesanan.tanggal),
                            pesanan.status,
                            pesanan.catatan ?: ""
                        )
                        appendLine(kolom.joinToString(",") { selCsv(it) })
                    }
                }

                file.writeText(isiCsv)

                // REQ-FILE-03: file dibaca kembali, isinya yang ditampilkan
                HasilApi.Sukses(HasilEkspor(namaFile = file.name, isi = file.readText()))
            } catch (e: IOException) {
                HasilApi.Gagal("Gagal menulis file riwayat pesanan")
            }
        }
    }

    // Setiap sel diberi tanda kutip supaya koma atau baris baru di catatan tidak merusak kolom
    private fun selCsv(nilai: String): String = "\"" + nilai.replace("\"", "\"\"") + "\""

    // "2026-12-22T04:30:00.000Z" -> "2026-12-22 11:30" (zona waktu perangkat)
    private fun tanggalCsv(iso: String): String {
        return try {
            val baca = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            val tanggal = baca.parse(iso) ?: return iso
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(tanggal)
        } catch (e: Exception) {
            iso
        }
    }
}