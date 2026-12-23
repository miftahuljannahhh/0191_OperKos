package com.example.operkos.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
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
    val snackbarHostState = remember { SnackbarHostState() }
    val daftarTab = listOf(
        TIPE_PESANAN_SAYA to R.string.tab_pesanan_saya,
        TIPE_PESANAN_MASUK to R.string.tab_pesanan_masuk
    )

    // Muat ulang setiap kali halaman ini tampil
    LaunchedEffect(Unit) { viewModel.muat() }

    // TAMBAHAN 1: pesan ekspor (misalnya "Belum ada pesanan untuk diekspor")
    LaunchedEffect(ui.pesan) {
        ui.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_pesanan)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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

                // TAMBAHAN 2: tombol Ekspor Riwayat (SRS 3.8.2)
                OutlinedButton(
                    onClick = viewModel::ekspor,
                    enabled = !ui.mengekspor,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.tombol_ekspor_riwayat))
                }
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

    // TAMBAHAN 3: REQ-FILE-03, isi file CSV yang dibaca kembali ditampilkan sebagai pratinjau
    ui.hasilEkspor?.let { hasil ->
        AlertDialog(
            onDismissRequest = viewModel::tutupHasilEkspor,
            title = { Text(stringResource(R.string.judul_hasil_ekspor)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.info_lokasi_ekspor, hasil.namaFile),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = hasil.isi,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState())
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::tutupHasilEkspor) {
                    Text(stringResource(R.string.tombol_tutup))
                }
            }
        )
    }
}