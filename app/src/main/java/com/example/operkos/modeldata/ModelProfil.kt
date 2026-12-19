package com.example.operkos.modeldata

import com.google.gson.annotations.SerializedName

// REQ-USR-05: Client hanya mengubah nama dan nomor HP
data class ProfilRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String
)