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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.modeldata.Akun
import com.example.operkos.viewmodel.DAFTAR_PERAN
import com.example.operkos.viewmodel.KelolaAkunViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

// SRS 3.7: menu Client milik Admin untuk mengelola akun, sekaligus tempat tombol Keluar (SRS 4.1)
@Composable
fun HalamanKelolaAkun(
    onKeluar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KelolaAkunViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilDialogKeluar by rememberSaveable { mutableStateOf(false) }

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
                judul = stringResource(R.string.judul_pengguna),
                onKeluar = { tampilDialogKeluar = true }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::bukaFormTambah) {
                Icon(Icons.Filled.PersonAdd, contentDescription = stringResource(R.string.tambah_akun))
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
            // REQ-USR-06: cari nama atau email
            KolomCari(
                nilai = ui.kataKunci,
                onNilaiBerubah = viewModel::ubahKataKunci,
                placeholder = stringResource(R.string.cari_akun)
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

            when {
                ui.memuat -> TampilanMemuat()
                ui.pesanMuat != null -> TampilanGagal(pesan = ui.pesanMuat, onCobaLagi = viewModel::muat)
                ui.daftar.isEmpty() -> TampilanKosong(pesan = stringResource(R.string.akun_kosong))
                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small)),
                    contentPadding = PaddingValues(bottom = 88.dp) // supaya baris terakhir tidak tertutup tombol +
                ) {
                    items(ui.daftar, key = { it.id }) { akun ->
                        KartuAkun(
                            akun = akun,
                            akunSendiri = viewModel.akunSendiri(akun.id),
                            onUbah = { viewModel.bukaFormUbah(akun) },
                            onHapus = { viewModel.mintaHapus(akun) }
                        )
                    }
                }
            }
        }
    }

    // REQ-USR-02 dan REQ-USR-03: dialog tambah / ubah akun
    ui.form?.let { form ->
        val tambah = form.idDiubah == null
        val sendiri = viewModel.akunSendiri(form.idDiubah)
        AlertDialog(
            onDismissRequest = viewModel::tutupForm,
            title = { Text(stringResource(if (tambah) R.string.tambah_akun else R.string.ubah_akun)) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    KolomIsian(
                        nilai = form.nama,
                        onNilaiBerubah = viewModel::ubahNama,
                        label = stringResource(R.string.label_nama),
                        pesanError = ui.errors["nama"]
                    )
                    if (tambah) {
                        KolomIsian(
                            nilai = form.email,
                            onNilaiBerubah = viewModel::ubahEmail,
                            label = stringResource(R.string.label_email),
                            pesanError = ui.errors["email"],
                            jenisKeyboard = KeyboardType.Email
                        )
                        KolomIsian(
                            nilai = form.noHp,
                            onNilaiBerubah = viewModel::ubahNoHp,
                            label = stringResource(R.string.label_no_hp),
                            pesanError = ui.errors["no_hp"],
                            jenisKeyboard = KeyboardType.Phone
                        )
                        KolomIsian(
                            nilai = form.password,
                            onNilaiBerubah = viewModel::ubahPassword,
                            label = stringResource(R.string.label_password),
                            pesanError = ui.errors["password"],
                            jenisKeyboard = KeyboardType.Password,
                            aksiIme = ImeAction.Done,
                            rahasia = true
                        )
                    } else {
                        // Email dan nomor HP hanya ditampilkan, tidak diubah oleh Admin
                        Text(
                            text = "${form.email} | ${form.noHp.ifBlank { "-" }}", // UBAH 2: "-" bila nomor HP kosong
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))

                    if (sendiri) {
                        // REQ-USR-03: Admin tidak dapat menurunkan peran atau menonaktifkan akunnya sendiri
                        Text(
                            text = stringResource(R.string.info_akun_sendiri),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        KolomPilihan(
                            nilai = form.role,
                            label = stringResource(R.string.label_peran),
                            pilihan = DAFTAR_PERAN,
                            onPilih = viewModel::pilihPeran,
                            pesanError = ui.errors["role"]
                        )
                        if (!tambah) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.padding_small)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.label_akun_aktif),
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(checked = form.aktif, onCheckedChange = viewModel::ubahAktif)
                            }
                        }
                    }
                }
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

    // TAMBAHAN 3: SRS 5.2, konfirmasi sebelum mengaktifkan atau menonaktifkan akun
    if (ui.konfirmasiStatus) {
        val form = ui.form
        if (form != null) {
            AlertDialog(
                onDismissRequest = viewModel::batalUbahStatus,
                title = { Text(stringResource(R.string.konfirmasi_status_akun_judul)) },
                text = {
                    Text(
                        stringResource(
                            if (form.aktif) R.string.konfirmasi_aktifkan_akun else R.string.konfirmasi_nonaktifkan_akun,
                            form.nama.trim()
                        )
                    )
                },
                confirmButton = {
                    TextButton(onClick = viewModel::lanjutUbahStatus) {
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
    }

    // REQ-USR-04: dialog konfirmasi hapus
    ui.akunDihapus?.let { akun ->
        AlertDialog(
            onDismissRequest = viewModel::batalHapus,
            title = { Text(stringResource(R.string.konfirmasi_hapus_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_hapus_akun, akun.nama)) },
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

    // Dialog konfirmasi keluar (sama seperti di Profil)
    if (tampilDialogKeluar) {
        AlertDialog(
            onDismissRequest = { tampilDialogKeluar = false },
            title = { Text(stringResource(R.string.konfirmasi_keluar_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_keluar_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialogKeluar = false
                    onKeluar()
                }) {
                    Text(stringResource(R.string.tombol_keluar))
                }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogKeluar = false }) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}

// REQ-USR-01: kartu berisi nama, email, nomor HP, peran, dan status
@Composable
private fun KartuAkun(
    akun: Akun,
    akunSendiri: Boolean,
    onUbah: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    KartuPutih(modifier = modifier.fillMaxWidth()) { // UBAH 3: kartu gaya modern
        Row(
            modifier = Modifier.padding(
                start = dimensionResource(R.dimen.padding_medium),
                end = dimensionResource(R.dimen.padding_small),
                top = dimensionResource(R.dimen.padding_small),
                bottom = dimensionResource(R.dimen.padding_small)
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (akunSendiri) stringResource(R.string.nama_akun_saya, akun.nama) else akun.nama,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(text = akun.email, style = MaterialTheme.typography.bodySmall)
                Text(text = akun.noHp ?: "-", style = MaterialTheme.typography.bodySmall) // UBAH 1: "-" bila nomor HP kosong
                Text(
                    text = "${akun.role} | " + stringResource(
                        if (akun.aktif) R.string.status_aktif else R.string.status_nonaktif
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (akun.aktif) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.error
                )
            }
            IconButton(onClick = onUbah) {
                Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.ubah))
            }
            // REQ-USR-04: Admin tidak dapat menghapus akunnya sendiri
            if (!akunSendiri) {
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