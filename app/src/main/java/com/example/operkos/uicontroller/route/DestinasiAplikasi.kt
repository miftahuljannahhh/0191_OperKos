package com.example.operkos.uicontroller.route

import com.example.operkos.R

object DestinasiLogin : DestinasiNavigasi {
    override val route = "login"
    override val titleRes = R.string.judul_login
}

object DestinasiRegister : DestinasiNavigasi {
    override val route = "register"
    override val titleRes = R.string.judul_register
}

// ===== Menu Client =====
object DestinasiBeranda : DestinasiNavigasi {
    override val route = "beranda"
    override val titleRes = R.string.judul_beranda
}

// TAMBAHAN 1: destinasi menu bawah Client
object DestinasiBarangSaya : DestinasiNavigasi {
    override val route = "barang_saya"
    override val titleRes = R.string.judul_barang_saya
}

object DestinasiPesanan : DestinasiNavigasi {
    override val route = "pesanan"
    override val titleRes = R.string.judul_pesanan
}

object DestinasiFavorit : DestinasiNavigasi {
    override val route = "favorit"
    override val titleRes = R.string.judul_favorit
}

object DestinasiProfil : DestinasiNavigasi {
    override val route = "profil"
    override val titleRes = R.string.judul_profil
}

// TAMBAHAN 2: destinasi menu bawah Admin
object DestinasiKategori : DestinasiNavigasi {
    override val route = "kategori"
    override val titleRes = R.string.judul_kategori
}

object DestinasiPengguna : DestinasiNavigasi {
    override val route = "pengguna"
    override val titleRes = R.string.judul_pengguna
}

// TAMBAHAN 3: form tambah/ubah barang. idBarang 0 = tambah, lebih dari 0 = ubah
object DestinasiFormBarang : DestinasiNavigasi {
    override val route = "form_barang"
    override val titleRes = R.string.judul_tambah_barang
    const val idBarangArg = "idBarang"
    val routeWithArgs = "$route?$idBarangArg={$idBarangArg}"
    fun rute(idBarang: Int = 0) = "$route?$idBarangArg=$idBarang"
}

// TAMBAHAN 4: detail barang (REQ-BRG-04)
object DestinasiDetailBarang : DestinasiNavigasi {
    override val route = "detail_barang"
    override val titleRes = R.string.judul_detail_barang
    const val idBarangArg = "idBarang"
    val routeWithArgs = "$route/{$idBarangArg}"
    fun rute(idBarang: Int) = "$route/$idBarang"
}

// TAMBAHAN 5: detail pesanan (REQ-PSN-02)
object DestinasiDetailPesanan : DestinasiNavigasi {
    override val route = "detail_pesanan"
    override val titleRes = R.string.judul_detail_pesanan
    const val idPesananArg = "idPesanan"
    val routeWithArgs = "$route/{$idPesananArg}"
    fun rute(idPesanan: Int) = "$route/$idPesanan"
}