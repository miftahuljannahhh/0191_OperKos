package com.example.operkos.uicontroller

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.operkos.uicontroller.route.DestinasiBarangSaya
import com.example.operkos.uicontroller.route.DestinasiBeranda
import com.example.operkos.uicontroller.route.DestinasiFavorit
import com.example.operkos.uicontroller.route.DestinasiKategori
import com.example.operkos.uicontroller.route.DestinasiNavigasi
import com.example.operkos.uicontroller.route.DestinasiPengguna
import com.example.operkos.uicontroller.route.DestinasiPesanan
import com.example.operkos.uicontroller.route.DestinasiProfil

data class ItemNavigasiBawah(
    val destinasi: DestinasiNavigasi,
    val ikon: ImageVector
)

// SRS 3.2.2: menu bawah Client
val menuClient = listOf(
    ItemNavigasiBawah(DestinasiBeranda, Icons.Filled.Home),
    ItemNavigasiBawah(DestinasiBarangSaya, Icons.Filled.Inventory2),
    ItemNavigasiBawah(DestinasiPesanan, Icons.Filled.ShoppingCart),
    ItemNavigasiBawah(DestinasiFavorit, Icons.Filled.Favorite),
    ItemNavigasiBawah(DestinasiProfil, Icons.Filled.Person)
)

// SRS 3.2.2: menu bawah Admin
val menuAdmin = listOf(
    ItemNavigasiBawah(DestinasiKategori, Icons.Filled.Category),
    ItemNavigasiBawah(DestinasiPengguna, Icons.Filled.Group)
)

@Composable
fun BarNavigasiBawah(
    navController: NavHostController,
    menu: List<ItemNavigasiBawah>
) {
    val entri by navController.currentBackStackEntryAsState()
    val ruteSekarang = entri?.destination?.route
    // TAMBAHAN 1: menu bawah hanya tampil di halaman menu, disembunyikan di halaman form
    if (ruteSekarang != null && menu.none { it.destinasi.route == ruteSekarang }) return

    NavigationBar {
        menu.forEach { item ->
            val judul = stringResource(item.destinasi.titleRes)
            NavigationBarItem(
                selected = ruteSekarang == item.destinasi.route,
                onClick = {
                    navController.navigate(item.destinasi.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(imageVector = item.ikon, contentDescription = judul) },
                label = { Text(judul) }
            )
        }
    }
}