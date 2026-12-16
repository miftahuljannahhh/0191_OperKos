package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

data class Pengguna(
    val id: Int,
    val nama: String,
    val email: String,
    @SerializedName("no_hp") val noHp: String,
    val role: String
)