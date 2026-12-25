package com.example.operkos.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.modeldata.Favorit
import com.example.operkos.viewmodel.FavoritViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanFavorit(
    onKlikBarang: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FavoritViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }

    // Muat ulang setiap kali halaman ini tampil
    LaunchedEffect(Unit) { viewModel.muat() }

    LaunchedEffect(ui.pesan) {
        ui.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_favorit)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
        ) {
            // REQ-FAV-04: cari judul barang atau isi catatan
            KolomCari(
                nilai = ui.kataKunci,
                onNilaiBerubah = viewModel::ubahKataKunci,
                placeholder = stringResource(R.string.cari_favorit)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

            when {
                ui.memuat -> TampilanMemuat()
                ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                ui.daftar.isEmpty() -> TampilanKosong(pesan = stringResource(R.string.favorit_kosong))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(bottom = dimensionResource(R.dimen.padding_medium))
                ) {
                    items(ui.daftar, key = { it.id }) { favorit ->
                        KartuFavorit(
                            favorit = favorit,
                            onKlik = { onKlikBarang(favorit.barangId) },
                            onUbah = { viewModel.bukaUbahCatatan(favorit) },
                            onHapus = { viewModel.mintaHapus(favorit) }
                        )
                    }
                }
            }
        }
    }

    // REQ-FAV-03: dialog ubah catatan (maksimal 200 karakter)
    ui.favoritDiubah?.let { favorit ->
        AlertDialog(
            onDismissRequest = viewModel::tutupUbahCatatan,
            title = { Text(stringResource(R.string.ubah_catatan)) },
            text = {
                Column {
                    Text(text = favorit.judul, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    KolomIsian(
                        nilai = ui.catatan,
                        onNilaiBerubah = viewModel::ubahCatatan,
                        label = stringResource(R.string.label_catatan_favorit),
                        pesanError = ui.errorCatatan,
                        aksiIme = ImeAction.Default,
                        banyakBaris = true
                    )
                    Text(
                        text = stringResource(R.string.jumlah_karakter_favorit, ui.catatan.trim().length),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::simpanCatatan, enabled = !ui.menyimpan) {
                    Text(stringResource(R.string.tombol_simpan))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::tutupUbahCatatan, enabled = !ui.menyimpan) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }

    // REQ-FAV-05: dialog konfirmasi hapus
    ui.favoritDihapus?.let { favorit ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_hapus_favorit, favorit.judul)) },
            confirmButton = {
                TextButton(onClick = viewModel::hapus, enabled = !ui.menghapus) {
                    Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalHapus, enabled = !ui.menghapus) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}

// REQ-FAV-02: kartu berisi foto, judul, harga, status, dan catatan. Barang Terjual diberi label "Terjual".
@Composable
private fun KartuFavorit(
    favorit: Favorit,
    onKlik: () -> Unit,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val terjual = favorit.status == "Terjual"
    KartuPutih(onKlik = onKlik, modifier = modifier.fillMaxWidth()) { // UBAH 2: kartu gaya modern
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = urlFoto(favorit.fotoUrl),
                contentDescription = favorit.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = favorit.judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatRupiah(favorit.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = favorit.status,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (terjual) FontWeight.Bold else FontWeight.Normal,
                    color = if (terjual) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = favorit.catatan ?: stringResource(R.string.belum_ada_catatan),
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = if (favorit.catatan == null) FontStyle.Italic else FontStyle.Normal,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column {
                IconButton(onClick = onUbah) {
                    Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.ubah_catatan))
                }
                IconButton(onClick = onHapus) {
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