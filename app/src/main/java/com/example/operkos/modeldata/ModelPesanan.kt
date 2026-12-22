package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

// Data pesanan dari GET /api/pesanan dan GET /api/pesanan/{id}
data class Pesanan(
    val id: Int,
    @SerializedName("barang_id") val barangId: Int,
    val judul: String,
    val harga: Double,
    @SerializedName("foto_url") val fotoUrl: String?,
    @SerializedName("pembeli_id") val pembeliId: Int,
    val pembeli: String,
    @SerializedName("penjual_id") val penjualId: Int,
    val penjual: String,
    val tanggal: String,
    val status: String,
    val catatan: String?,
    // REQ-PSN-02: nomor HP pihak lawan hanya terisi saat Disetujui atau Selesai
    @SerializedName("hp_pembeli") val hpPembeli: String?,
    @SerializedName("hp_penjual") val hpPenjual: String?
)

// REQ-PSN-01: catatan opsional, maksimal 300 karakter
data class PesananRequest(
    @SerializedName("barang_id") val barangId: Int,
    val catatan: String?
)

// REQ-PSN-03: status baru pesanan
data class UbahStatusRequest(
    val status: String
)