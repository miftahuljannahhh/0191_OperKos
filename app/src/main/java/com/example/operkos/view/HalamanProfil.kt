package com.example.operkos.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
// TAMBAHAN 2: ikon tombol Edit Profil
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.PenyediaViewModel
import com.example.operkos.viewmodel.ProfilViewModel

@Composable
fun HalamanProfil(
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfilViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogKeluar by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(ui.pesanSimpan) {
        ui.pesanSimpan?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.pesanSimpanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = stringResource(R.string.judul_profil)) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when {
                ui.memuat -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))

                ui.pesanMuat != null -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(dimensionResource(R.dimen.padding_large)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = ui.pesanMuat, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                    Button(onClick = viewModel::muat) { Text(stringResource(R.string.tombol_coba_lagi)) }
                }

                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(dimensionResource(R.dimen.padding_large))
                ) {
                    // UBAH 1: mode lihat menampilkan data, mode ubah menampilkan kolom isian
                    if (!ui.modeUbah) {
                        InfoProfil(label = stringResource(R.string.label_nama), nilai = ui.nama)
                        InfoProfil(label = stringResource(R.string.label_no_hp), nilai = ui.noHp)
                    }
                    InfoProfil(label = stringResource(R.string.label_email), nilai = ui.email)
                    InfoProfil(
                        label = stringResource(R.string.label_peran),
                        nilai = if (ui.role == "ADMIN") "Admin" else "Client"
                    )
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                    if (ui.modeUbah) {
                        KolomIsian(
                            nilai = ui.nama,
                            onNilaiBerubah = viewModel::ubahNama,
                            label = stringResource(R.string.label_nama),
                            pesanError = ui.errors["nama"]
                        )
                        KolomIsian(
                            nilai = ui.noHp,
                            onNilaiBerubah = viewModel::ubahNoHp,
                            label = stringResource(R.string.label_no_hp),
                            pesanError = ui.errors["no_hp"],
                            jenisKeyboard = KeyboardType.Phone,
                            aksiIme = ImeAction.Done
                        )

                        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
                        Button(
                            onClick = viewModel::simpan,
                            enabled = !ui.menyimpan,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (ui.menyimpan) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                Text(stringResource(R.string.tombol_simpan))
                            }
                        }
                        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                        OutlinedButton(
                            onClick = viewModel::batalUbah,
                            enabled = !ui.menyimpan,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.tombol_batal))
                        }
                    } else {
                        // TAMBAHAN 1: tombol Edit Profil untuk masuk mode ubah
                        Button(
                            onClick = viewModel::mulaiUbah,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null)
                            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
                            Text(stringResource(R.string.tombol_edit_profil))
                        }
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                    OutlinedButton(
                        onClick = { tampilDialogKeluar = true },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        )
                    ) {
                        Text(stringResource(R.string.tombol_keluar))
                    }
                }
            }
        }
    }

    if (tampilDialogKeluar) {
        AlertDialog(
            onDismissRequest = { tampilDialogKeluar = false },
            title = { Text(stringResource(R.string.konfirmasi_keluar_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_keluar_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialogKeluar = false
                    onKeluar()
                }) { Text(stringResource(R.string.tombol_keluar)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogKeluar = false }) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}

@Composable
private fun InfoProfil(label: String, nilai: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_small))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = nilai, style = MaterialTheme.typography.bodyLarge)
    }
}