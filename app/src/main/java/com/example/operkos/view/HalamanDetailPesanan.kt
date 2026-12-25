package com.example.operkos.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.viewmodel.DetailPesananViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanDetailPesanan(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DetailPesananViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val pesanDihapus = stringResource(R.string.pesan_pesanan_dihapus)

    LaunchedEffect(ui.pesan) {
        ui.pesan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanDitampilkan()
        }
    }

    LaunchedEffect(ui.dihapus) {
        if (ui.dihapus) {
            Toast.makeText(context, pesanDihapus, Toast.LENGTH_SHORT).show()
            onKembali()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            OperKosTopAppBar(
                judul = stringResource(R.string.judul_detail_pesanan),
                onKembali = onKembali
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val pesanan = ui.pesanan
        when {
            ui.memuat -> TampilanMemuat(modifier = Modifier.padding(innerPadding))

            ui.pesanMuat != null -> TampilanGagal(
                pesan = ui.pesanMuat,
                onCobaLagi = viewModel::muat,
                modifier = Modifier.padding(innerPadding)
            )

            pesanan != null -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_large))
            ) {
                // Ringkasan barang yang dipesan
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = urlFoto(pesanan.fotoUrl),
                        contentDescription = pesanan.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = pesanan.judul, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = formatRupiah(pesanan.harga),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = pesanan.status,
                            style = MaterialTheme.typography.labelLarge,
                            color = warnaStatusPesanan(pesanan.status)
                        )
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                BarisInfoPesanan(label = stringResource(R.string.label_pembeli), nilai = pesanan.pembeli)
                BarisInfoPesanan(label = stringResource(R.string.label_penjual), nilai = pesanan.penjual)
                BarisInfoPesanan(label = stringResource(R.string.label_tanggal), nilai = formatTanggal(pesanan.tanggal))
                BarisInfoPesanan(
                    label = stringResource(R.string.label_catatan),
                    nilai = pesanan.catatan?.takeIf { it.isNotBlank() } ?: stringResource(R.string.tanpa_catatan)
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                // REQ-PSN-02: nomor HP pihak lawan hanya tampil saat Disetujui atau Selesai
                val hpLawan = if (ui.sebagaiPenjual) pesanan.hpPembeli else pesanan.hpPenjual
                if (hpLawan != null) {
                    BarisInfoPesanan(
                        label = stringResource(
                            if (ui.sebagaiPenjual) R.string.label_hp_pembeli else R.string.label_hp_penjual
                        ),
                        nilai = hpLawan
                    )
                } else {
                    Text(
                        text = stringResource(R.string.info_hp_tersembunyi),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

                // TAMBAHAN 1: SRS 5.2, peringatan serah terima di tempat aman saat pesanan Disetujui
                if (pesanan.status == "Disetujui") {
                    Text(
                        text = stringResource(R.string.peringatan_serah_terima),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                }

                // REQ-PSN-07: keterangan pembayaran di luar aplikasi
                Text(
                    text = stringResource(R.string.info_pembayaran),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

                // REQ-PSN-03: tombol ubah status sesuai peran dan status saat ini
                viewModel.pilihanStatus().forEach { status ->
                    val label = when (status) {
                        "Disetujui" -> stringResource(R.string.tombol_setujui)
                        "Selesai" -> stringResource(R.string.tombol_selesai)
                        else -> if (ui.sebagaiPenjual && pesanan.status == "Diajukan") {
                            stringResource(R.string.tombol_tolak)
                        } else {
                            stringResource(R.string.tombol_batalkan_pesanan)
                        }
                    }
                    if (status == "Dibatalkan") {
                        OutlinedButton(
                            onClick = { viewModel.mintaUbahStatus(status) },
                            enabled = !ui.memproses,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) { Text(label) }
                    } else {
                        Button(
                            onClick = { viewModel.mintaUbahStatus(status) },
                            enabled = !ui.memproses,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(label) }
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                }

                // REQ-PSN-06: pembeli menghapus pesanan Selesai atau Dibatalkan
                if (viewModel.bolehHapus()) {
                    OutlinedButton(
                        onClick = viewModel::mintaHapus,
                        enabled = !ui.memproses,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) { Text(stringResource(R.string.tombol_hapus_pesanan)) }
                }
            }
        }
    }

    // Dialog konfirmasi ubah status (SRS 3.5.2)
    ui.statusDikonfirmasi?.let { status ->
        AlertDialog(
            onDismissRequest = viewModel::batalUbahStatus,
            title = { Text(stringResource(R.string.konfirmasi_status_judul)) },
            text = {
                Text(
                    if (status == "Selesai") stringResource(R.string.konfirmasi_status_selesai)
                    else stringResource(R.string.konfirmasi_status_isi, status)
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::konfirmasiUbahStatus) {
                    Text(stringResource(R.string.tombol_ya_ubah))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalUbahStatus) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }

    // Dialog konfirmasi hapus (REQ-PSN-06)
    if (ui.konfirmasiHapus) {
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_hapus_pesanan)) },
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

@Composable
private fun BarisInfoPesanan(label: String, nilai: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(120.dp)
        )
        Text(text = nilai, style = MaterialTheme.typography.bodyMedium)
    }
}