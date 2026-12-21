package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

data class Barang(
    val id: Int,
    val judul: String,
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