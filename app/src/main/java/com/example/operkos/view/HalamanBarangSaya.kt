package com.example.operkos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.BarangSayaViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanBarangSaya(
    onTambah: () -> Unit,
    onUbah: (Int) -> Unit,
    onKlikBarang: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BarangSayaViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang setiap kali halaman ini tampil (misalnya setelah kembali dari form)
    LaunchedEffect(Unit) { viewModel.muat() }

    LaunchedEffect(ui.pesan) {
        ui.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_barang_saya)) },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambah) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.judul_tambah_barang))
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
        ) {
            KolomCari(
                nilai = ui.kataKunci,
                onNilaiBerubah = viewModel::ubahKataKunci,
                placeholder = stringResource(R.string.cari_barang_saya)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

            when {
                ui.memuat -> TampilanMemuat()
                ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                ui.daftar.isEmpty() -> TampilanKosong(pesan = stringResource(R.string.barang_saya_kosong))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(bottom = 88.dp) // supaya kartu terakhir tidak tertutup tombol +
                ) {
                    items(ui.daftar, key = { it.id }) { barang ->
                        Column {
                            KartuBarang(
                                barang = barang,
                                onKlik = { onKlikBarang(barang.id) },
                                tampilkanPenjual = false,
                                tampilkanStatus = true
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                // REQ-BRG-06: barang Terjual tidak dapat diubah
                                if (barang.status != "Terjual") {
                                    TextButton(onClick = { onUbah(barang.id) }) {
                                        Text(stringResource(R.string.ubah))
                                    }
                                }
                                TextButton(onClick = { viewModel.mintaHapus(barang) }) {
                                    Text(
                                        text = stringResource(R.string.hapus),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus (REQ-BRG-06)
    ui.barangDihapus?.let { barang ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_hapus_barang, barang.judul)) },
            confirmButton = {
                TextButton(onClick = viewModel::konfirmasiHapus) {
                    Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalHapus) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}