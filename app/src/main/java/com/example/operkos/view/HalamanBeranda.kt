package com.example.operkos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.KatalogViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanBeranda(
    onKlikBarang: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KatalogViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_beranda)) }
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
                placeholder = stringResource(R.string.cari_barang)
            )

            // Filter kategori
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.padding_small))
            ) {
                item {
                    FilterChip(
                        selected = ui.kategoriDipilih == null,
                        onClick = { viewModel.pilihKategori(null) },
                        label = { Text(stringResource(R.string.semua_kategori)) }
                    )
                }
                items(ui.daftarKategori, key = { it.id }) { kategori ->
                    FilterChip(
                        selected = ui.kategoriDipilih == kategori.id,
                        onClick = { viewModel.pilihKategori(kategori.id) },
                        label = { Text(kategori.nama) }
                    )
                }
            }

            when {
                ui.memuat -> TampilanMemuat()
                ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                ui.daftar.isEmpty() -> TampilanKosong(pesan = stringResource(R.string.katalog_kosong))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_medium))
                ) {
                    items(ui.daftar, key = { it.id }) { barang ->
                        KartuBarang(barang = barang, onKlik = { onKlikBarang(barang.id) })
                    }
                }
            }
        }
    }
}