package com.example.operkos.view

import com.example.operkos.repositori.BASE_URL
import java.text.NumberFormat
import java.util.Locale

// UBAH 1: harga bertipe Double (NUMERIC(12,2) pada RAT). 150000.0 -> "Rp150.000"
fun formatRupiah(harga: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
    format.maximumFractionDigits = 0
    return format.format(harga)
}

// "/uploads/abc.jpg" -> "http://10.0.2.2:3000/uploads/abc.jpg"
fun urlFoto(path: String?): String? = path?.let { BASE_URL.trimEnd('/') + it }