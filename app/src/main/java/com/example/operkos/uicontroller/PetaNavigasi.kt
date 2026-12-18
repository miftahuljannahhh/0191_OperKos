package com.example.operkos.uicontroller

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.operkos.uicontroller.route.DestinasiBeranda
import com.example.operkos.uicontroller.route.DestinasiLogin
import com.example.operkos.uicontroller.route.DestinasiRegister
import com.example.operkos.view.HalamanLogin

@Composable
fun PetaNavigasi(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DestinasiLogin.route,
        modifier = modifier
    ) {
        // UBAH 1: layar Login sungguhan
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoginBerhasil = {
                    navController.navigate(DestinasiBeranda.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(DestinasiRegister.route) }
            )
        }
        composable(DestinasiRegister.route) { HalamanSementara(stringResource(DestinasiRegister.titleRes)) }
        composable(DestinasiBeranda.route) { HalamanSementara(stringResource(DestinasiBeranda.titleRes)) }
    }
}

@Composable
private fun HalamanSementara(judul: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = judul)
    }
}