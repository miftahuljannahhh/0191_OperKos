package com.example.operkos.uicontroller

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.operkos.uicontroller.route.DestinasiBarangSaya
import com.example.operkos.uicontroller.route.DestinasiBeranda
import com.example.operkos.uicontroller.route.DestinasiDetailBarang
import com.example.operkos.uicontroller.route.DestinasiDetailPesanan
import com.example.operkos.uicontroller.route.DestinasiFavorit
import com.example.operkos.uicontroller.route.DestinasiFormBarang
import com.example.operkos.uicontroller.route.DestinasiKategori
import com.example.operkos.uicontroller.route.DestinasiPengguna
import com.example.operkos.uicontroller.route.DestinasiPesanan
import com.example.operkos.uicontroller.route.DestinasiProfil
import com.example.operkos.view.HalamanBarangSaya
import com.example.operkos.view.HalamanBeranda
import com.example.operkos.view.HalamanDetailBarang
import com.example.operkos.view.HalamanDetailPesanan
// TAMBAHAN 4: halaman Favorit
import com.example.operkos.view.HalamanFavorit
import com.example.operkos.view.HalamanFormBarang
import com.example.operkos.view.HalamanKategori
import com.example.operkos.view.HalamanPesanan
import com.example.operkos.view.HalamanProfil
import com.example.operkos.view.HalamanSementara

@Composable
fun HalamanUtamaClient(
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    Scaffold(
        modifier = modifier,
        bottomBar = { BarNavigasiBawah(navController = navController, menu = menuClient) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiBeranda.route,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        ) {
            composable(DestinasiBeranda.route) {
                HalamanBeranda(
                    onKlikBarang = { id -> navController.navigate(DestinasiDetailBarang.rute(id)) }
                )
            }
            composable(DestinasiBarangSaya.route) {
                HalamanBarangSaya(
                    onTambah = { navController.navigate(DestinasiFormBarang.rute()) },
                    onUbah = { id -> navController.navigate(DestinasiFormBarang.rute(id)) },
                    onKlikBarang = { id -> navController.navigate(DestinasiDetailBarang.rute(id)) }
                )
            }
            composable(
                route = DestinasiFormBarang.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiFormBarang.idBarangArg) {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) {
                HalamanFormBarang(onKembali = { navController.navigateUp() })
            }
            composable(
                route = DestinasiDetailBarang.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailBarang.idBarangArg) { type = NavType.IntType }
                )
            ) {
                HalamanDetailBarang(onKembali = { navController.navigateUp() })
            }
            // UBAH 8: klik pesanan membuka detail pesanan
            composable(DestinasiPesanan.route) {
                HalamanPesanan(
                    onKlikPesanan = { id -> navController.navigate(DestinasiDetailPesanan.rute(id)) }
                )
            }
            // TAMBAHAN 3: detail pesanan
            composable(
                route = DestinasiDetailPesanan.routeWithArgs,
                arguments = listOf(
                    navArgument(DestinasiDetailPesanan.idPesananArg) { type = NavType.IntType }
                )
            ) {
                HalamanDetailPesanan(onKembali = { navController.navigateUp() })
            }
            // UBAH 9: halaman Favorit, klik kartu membuka detail barang
            composable(DestinasiFavorit.route) {
                HalamanFavorit(
                    onKlikBarang = { id -> navController.navigate(DestinasiDetailBarang.rute(id)) }
                )
            }
            composable(DestinasiProfil.route) {
                HalamanProfil(onKeluar = onKeluar)
            }
        }
    }
}

@Composable
fun HalamanUtamaAdmin(
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    Scaffold(
        modifier = modifier,
        bottomBar = { BarNavigasiBawah(navController = navController, menu = menuAdmin) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DestinasiKategori.route,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding)
        ) {
            composable(DestinasiKategori.route) { HalamanKategori() }
            // SRS 4.1: logout Admin ada di halaman Pengguna
            composable(DestinasiPengguna.route) {
                HalamanSementara(stringResource(DestinasiPengguna.titleRes), onKeluar = onKeluar)
            }
        }
    }
}