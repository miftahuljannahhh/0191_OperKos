package com.example.operkos.view

import com.example.operkos.repositori.BASE_URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// UBAH 1: harga bertipe Double (NUMERIC(12,2) pada RAT). 150000.0 -> "Rp150.000"
fun formatRupiah(harga: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = 0
    return format.format(harga)
}

// "/uploads/abc.jpg" -> "http://10.0.2.2:3000/uploads/abc.jpg"
fun urlFoto(path: String?): String? = path?.let { BASE_URL.trimEnd('/') + it }

// TAMBAHAN 1: "2026-12-22T04:30:00.000Z" -> "22 Des 2026, 11.30" (mengikuti zona waktu perangkat)
fun formatTanggal(iso: String): String {
    return try {
        val baca = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val tulis = SimpleDateFormat("d MMM yyyy, HH.mm", Locale.forLanguageTag("id-ID"))
        val tanggal = baca.parse(iso) ?: return iso
        tulis.format(tanggal)
    } catch (e: Exception) {
        iso
    }
}