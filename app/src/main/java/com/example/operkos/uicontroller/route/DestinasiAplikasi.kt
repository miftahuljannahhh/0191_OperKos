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

object DestinasiBeranda : DestinasiNavigasi {
    override val route = "beranda"
    override val titleRes = R.string.judul_beranda
}