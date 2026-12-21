package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

data class Barang(
    val id: Int,
    val judul: String,
    // UBAH 1: NUMERIC(12,2) pada RAT
    val harga: Double,
    val kondisi: String,
    val deskripsi: String,
    @SerializedName("foto_url") val fotoUrl: String?,
    val status: String,
    val dibuat: String,
    @SerializedName("kategori_id") val kategoriId: Int,
    val kategori: String,
    @SerializedName("penjual_id") val penjualId: Int,
    val penjual: String
)

// TAMBAHAN 1: isi form tambah/ubah barang (REQ-BRG-01)
data class DataBarang(
    val judul: String,
    val harga: String,
    val kategoriId: Int,
    val kondisi: String,
    val deskripsi: String
)