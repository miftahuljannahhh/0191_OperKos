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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.KategoriViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanKategori(
    modifier: Modifier = Modifier,
    viewModel: KategoriViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(ui.pesan) {
        ui.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_kategori)) },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::bukaFormTambah) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tambah_kategori))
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
                placeholder = stringResource(R.string.cari_kategori)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

            when {
                ui.memuat -> TampilanMemuat()
                ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                ui.daftar.isEmpty() -> TampilanKosong(pesan = stringResource(R.string.kategori_kosong))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(bottom = 88.dp) // supaya baris terakhir tidak tertutup tombol +
                ) {
                    items(ui.daftar, key = { it.id }) { kategori ->
                        KartuPutih(modifier = Modifier.fillMaxWidth()) { // UBAH 1: kartu gaya modern
                            Row(
                                modifier = Modifier.padding(
                                    start = dimensionResource(R.dimen.padding_medium),
                                    end = dimensionResource(R.dimen.padding_small),
                                    top = dimensionResource(R.dimen.padding_small),
                                    bottom = dimensionResource(R.dimen.padding_small)
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = kategori.nama,
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.bukaFormUbah(kategori) }) {
                                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.ubah))
                                }
                                IconButton(onClick = { viewModel.mintaHapus(kategori) }) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.hapus),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog form tambah / ubah
    if (ui.formTerbuka) {
        AlertDialog(
            onDismissRequest = { if (!ui.menyimpan) viewModel.tutupForm() },
            title = {
                Text(
                    stringResource(
                        if (ui.idDiubah == null) R.string.tambah_kategori else R.string.ubah_kategori
                    )
                )
            },
            text = {
                KolomIsian(
                    nilai = ui.namaForm,
                    onNilaiBerubah = viewModel::ubahNamaForm,
                    label = stringResource(R.string.label_nama_kategori),
                    pesanError = ui.errorNama,
                    aksiIme = ImeAction.Done
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::simpanForm, enabled = !ui.menyimpan) {
                    Text(stringResource(R.string.tombol_simpan))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::tutupForm, enabled = !ui.menyimpan) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }

    // TAMBAHAN 1: dialog konfirmasi ubah kategori (REQ-KAT-04)
    if (ui.konfirmasiUbah) {
        AlertDialog(
            onDismissRequest = viewModel::batalUbah,
            title = { Text(stringResource(R.string.konfirmasi_ubah_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_ubah_kategori, ui.namaForm.trim())) },
            confirmButton = {
                TextButton(onClick = viewModel::lanjutUbah) {
                    Text(stringResource(R.string.tombol_ya_ubah))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalUbah) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }

    // Dialog konfirmasi hapus
    ui.kategoriDihapus?.let { kategori ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_hapus_kategori, kategori.nama)) },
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