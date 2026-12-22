package com.example.operkos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.DAFTAR_STATUS_PESANAN
import com.example.operkos.viewmodel.PenyediaViewModel
import com.example.operkos.viewmodel.PesananViewModel
import com.example.operkos.viewmodel.TIPE_PESANAN_MASUK
import com.example.operkos.viewmodel.TIPE_PESANAN_SAYA

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanPesanan(
    onKlikPesanan: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val daftarTab = listOf(
        TIPE_PESANAN_SAYA to R.string.tab_pesanan_saya,
        TIPE_PESANAN_MASUK to R.string.tab_pesanan_masuk
    )

    // Muat ulang setiap kali halaman ini tampil
    LaunchedEffect(Unit) { viewModel.muat() }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_pesanan)) }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            // REQ-PSN-02: tab Pesanan Saya (pembeli) dan Pesanan Masuk (penjual)
            PrimaryTabRow(selectedTabIndex = daftarTab.indexOfFirst { it.first == ui.tipe }) {
                daftarTab.forEach { (tipe, judulRes) ->
                    Tab(
                        selected = ui.tipe == tipe,
                        onClick = { viewModel.pilihTipe(tipe) },
                        text = { Text(stringResource(judulRes)) }
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium))) {
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                // REQ-PSN-07: keterangan pembayaran di luar aplikasi
                Text(
                    text = stringResource(R.string.info_pembayaran),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

                // REQ-PSN-05: cari nama barang
                KolomCari(
                    nilai = ui.kataKunci,
                    onNilaiBerubah = viewModel::ubahKataKunci,
                    placeholder = stringResource(R.string.cari_pesanan)
                )

                // REQ-PSN-05: saring status
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(vertical = dimensionResource(R.dimen.padding_small))
                ) {
                    item {
                        FilterChip(
                            selected = ui.statusDipilih == null,
                            onClick = { viewModel.pilihStatus(null) },
                            label = { Text(stringResource(R.string.semua_status)) }
                        )
                    }
                    items(DAFTAR_STATUS_PESANAN) { status ->
                        FilterChip(
                            selected = ui.statusDipilih == status,
                            onClick = { viewModel.pilihStatus(status) },
                            label = { Text(status) }
                        )
                    }
                }

                when {
                    ui.memuat -> TampilanMemuat()
                    ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                    ui.daftar.isEmpty() -> TampilanKosong(
                        pesan = stringResource(
                            if (ui.tipe == TIPE_PESANAN_SAYA) R.string.pesanan_saya_kosong
                            else R.string.pesanan_masuk_kosong
                        )
                    )
                    else -> LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                        contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_medium))
                    ) {
                        items(ui.daftar, key = { it.id }) { pesanan ->
                            KartuPesanan(
                                pesanan = pesanan,
                                sebagaiPenjual = ui.tipe == TIPE_PESANAN_MASUK,
                                onKlik = { onKlikPesanan(pesanan.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}