package com.example.operkos.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.operkos.uicontroller.route.DestinasiLogin
import com.example.operkos.uicontroller.route.DestinasiRegister
import com.example.operkos.view.HalamanLogin
import com.example.operkos.view.HalamanRegister
import com.example.operkos.viewmodel.PenyediaViewModel
import com.example.operkos.viewmodel.SesiViewModel
import com.example.operkos.viewmodel.StatusSesi

// UBAH 1: layar yang tampil ditentukan oleh status sesi, bukan lagi selalu mulai dari Login
@Composable
fun PetaNavigasi(
    modifier: Modifier = Modifier,
    sesiViewModel: SesiViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val sesi by sesiViewModel.sesi.collectAsStateWithLifecycle()

    when (val s = sesi) {
        StatusSesi.Memuat -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        StatusSesi.BelumMasuk -> NavigasiAuth(modifier = modifier)
        // UBAH 2: halaman utama sesuai peran (REQ-ROLE-02, REQ-ROLE-03)
        is StatusSesi.Masuk ->
            if (s.role == "ADMIN") {
                HalamanUtamaAdmin(onKeluar = sesiViewModel::logout, modifier = modifier)
            } else {
                HalamanUtamaClient(onKeluar = sesiViewModel::logout, modifier = modifier)
            }
    }
}

// Login dan Register. Setelah login berhasil, token tersimpan dan
// PetaNavigasi otomatis berpindah ke halaman utama.
@Composable
private fun NavigasiAuth(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginBerhasil = {},
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegisterBerhasil = { navController.popBackStack() },
                onKeLogin = { navController.popBackStack() }
            )
        }
    }
}