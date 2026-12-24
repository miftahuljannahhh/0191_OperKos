package com.example.operkos.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
// TAMBAHAN 1: ikon favorit
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.viewmodel.DetailBarangViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanDetailBarang(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailBarangViewModel = viewModel(factory = PenyediaViewModel.Factory)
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
        topBar = {
            OperKosTopAppBar(
                judul = stringResource(R.string.judul_detail_barang),
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val barang = ui.barang
        when {
            ui.memuat -> TampilanMemuat(modifier = Modifier.padding(innerPadding))

            ui.pesanMuat != null -> TampilanGagal(
                pesan = ui.pesanMuat,
                onCobaLagi = viewModel::muat,
                modifier = Modifier.padding(innerPadding)
            )

            barang != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
            ) {
                // REQ-BRG-04: foto ditampilkan dengan AsyncImage
                AsyncImage(
                    model = urlFoto(barang.fotoUrl),
                    contentDescription = barang.judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )

                Column(modifier = Modifier.padding(dimensionResource(R.dimen.padding_large))) {
                    // TAMBAHAN 2: judul dan ikon Favorit (REQ-FAV-01), tidak tampil untuk barang sendiri
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = barang.judul,
                            style = MaterialTheme.typography.headlineSmall,
                            modifier = Modifier.weight(1f)
                        )
                        if (!ui.milikSendiri) {
                            val sudahFavorit = ui.idFavorit != null
                            IconButton(onClick = viewModel::tambahFavorit, enabled = !ui.prosesFavorit) {
                                Icon(
                                    imageVector = if (sudahFavorit) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = stringResource(
                                        if (sudahFavorit) R.string.sudah_favorit else R.string.tambah_favorit
                                    ),
                                    tint = if (sudahFavorit) MaterialTheme.colorScheme.error
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = formatRupiah(barang.harga),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = barang.status,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (barang.status == "Terjual") MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.tertiary
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                    BarisInfo(label = stringResource(R.string.label_kategori), nilai = barang.kategori)
                    BarisInfo(label = stringResource(R.string.label_kondisi), nilai = barang.kondisi)
                    BarisInfo(label = stringResource(R.string.label_penjual), nilai = barang.penjual)

                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    Text(
                        text = stringResource(R.string.label_deskripsi),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(text = barang.deskripsi, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

                    when {
                        // REQ-BRG-04: tombol Pesan tidak tampil untuk barang sendiri
                        ui.milikSendiri -> Text(
                            text = stringResource(R.string.barang_milik_sendiri),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        barang.status != "Tersedia" -> Text(
                            text = stringResource(R.string.barang_sudah_terjual),
                            color = MaterialTheme.colorScheme.error
                        )
                        else -> {
                            // REQ-PSN-07: keterangan pembayaran di luar aplikasi
                            Text(
                                text = stringResource(R.string.info_pembayaran),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                            Button(
                                onClick = viewModel::bukaDialogPesan,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(stringResource(R.string.tombol_pesan))
                            }
                        }
                    }
                }
            }
        }
    }

    // REQ-PSN-01: dialog ajukan pesanan dengan catatan opsional
    if (ui.dialogPesan) {
        AlertDialog(
            onDismissRequest = viewModel::tutupDialogPesan,
            title = { Text(stringResource(R.string.judul_ajukan_pesanan)) },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.info_pembayaran),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    KolomIsian(
                        nilai = ui.catatan,
                        onNilaiBerubah = viewModel::ubahCatatan,
                        label = stringResource(R.string.label_catatan_pesanan),
                        pesanError = ui.errorCatatan,
                        aksiIme = ImeAction.Default,
                        banyakBaris = true
                    )
                    Text(
                        text = stringResource(R.string.jumlah_karakter, ui.catatan.trim().length),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::kirimPesanan, enabled = !ui.mengirim) {
                    Text(stringResource(R.string.tombol_ajukan))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::tutupDialogPesan, enabled = !ui.mengirim) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}

@Composable
private fun BarisInfo(label: String, nilai: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(96.dp)
        )
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium)
    }
}