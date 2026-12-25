package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

// REQ-USR-01: data akun untuk Admin (nama, email, nomor HP, peran, status). Tanpa password.
data class Akun(
    val id: Int,
    val nama: String,
    val email: String,
    // UBAH 1: nomor HP boleh kosong (akun Admin dari seed tidak punya nomor HP)
    @SerializedName("no_hp") val noHp: String?,
    val role: String,
    val aktif: Boolean
)

// REQ-USR-02: Admin menambah akun dengan peran
data class TambahAkunRequest(
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val password: String,
    val role: String
)

// REQ-USR-03: Admin mengubah nama, peran, dan status aktif
data class UbahAkunRequest(
    val nama: String,
    val role: String,
    val aktif: Boolean
)