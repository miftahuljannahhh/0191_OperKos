package com.example.operkos.modeldata

// Hasil pemanggilan API: berhasil membawa data, gagal membawa pesan dan galat per kolom
sealed interface HasilApi<out T> {
    data class Sukses<T>(val data: T) : HasilApi<T>
    data class Gagal(
        val pesan: String,
        val errors: Map<String, String> = emptyMap(),
        val kode: Int = 0
    ) : HasilApi<Nothing>
}