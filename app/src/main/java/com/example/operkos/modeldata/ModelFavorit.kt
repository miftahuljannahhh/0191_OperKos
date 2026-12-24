package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

// Data favorit dari GET /api/favorit (REQ-FAV-02): foto, judul, harga, status, dan catatan
data class Favorit(
    val id: Int,
    @SerializedName("barang_id") val barangId: Int,
    val catatan: String?,
    val judul: String,
    val harga: Double,
    @SerializedName("foto_url") val fotoUrl: String?,
    val status: String
)

// REQ-FAV-01: simpan barang ke favorit, catatan opsional
data class FavoritRequest(
    @SerializedName("barang_id") val barangId: Int,
    val catatan: String?
)

// REQ-FAV-03: ubah catatan favorit (maksimal 200 karakter)
data class CatatanFavoritRequest(
    val catatan: String?
)

// Respons POST /api/favorit: {"pesan": "...", "id": 1}
data class TambahFavoritResponse(
    val pesan: String,
    val id: Int
)