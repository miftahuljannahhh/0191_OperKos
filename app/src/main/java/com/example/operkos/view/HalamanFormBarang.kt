package com.example.operkos.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.viewmodel.DAFTAR_KONDISI
import com.example.operkos.viewmodel.FormBarangViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanFormBarang(
    onKembali: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FormBarangViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val pesanBerhasil = stringResource(
        if (ui.modeUbah) R.string.pesan_barang_diperbarui else R.string.pesan_barang_ditambahkan
    )

    // REQ-BRG-02, REQ-FILE-04: foto hanya dari galeri (Photo Picker), tanpa kamera
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> viewModel.pilihFoto(uri) }

    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) {
            Toast.makeText(context, pesanBerhasil, Toast.LENGTH_SHORT).show()
            onKembali()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            OperKosTopAppBar(
                judul = stringResource(
                    if (ui.modeUbah) R.string.judul_ubah_barang else R.string.judul_tambah_barang
                ),
                onKembali = onKembali
            )
        }
    ) { innerPadding ->
        when {
            ui.memuat -> TampilanMemuat(modifier = Modifier.padding(innerPadding))

            ui.pesanMuat != null -> TampilanGagal(
                pesan = ui.pesanMuat,
                onCobaLagi = viewModel::muatBarang,
                modifier = Modifier.padding(innerPadding)
            )

            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_large))
            ) {
                // Pratinjau foto: dari salinan di penyimpanan internal (REQ-FILE-01),
                // atau foto lama dari server saat mengubah barang
                val modelFoto: Any? = ui.fotoSalinan ?: urlFoto(ui.fotoLamaUrl)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    if (modelFoto != null) {
                        AsyncImage(
                            model = modelFoto,
                            contentDescription = stringResource(R.string.pratinjau_foto),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(
                            text = stringResource(R.string.foto_belum_dipilih),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                OutlinedButton(
                    onClick = {
                        pemilihFoto.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !ui.menyimpan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        stringResource(
                            if (modelFoto == null) R.string.tombol_pilih_foto else R.string.tombol_ganti_foto
                        )
                    )
                }
                val errorFoto = ui.errors["foto"]
                Text(
                    text = errorFoto ?: stringResource(R.string.info_foto),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (errorFoto != null) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))

                KolomIsian(
                    nilai = ui.judul,
                    onNilaiBerubah = viewModel::ubahJudul,
                    label = stringResource(R.string.label_judul),
                    pesanError = ui.errors["judul"]
                )
                KolomIsian(
                    nilai = ui.harga,
                    onNilaiBerubah = viewModel::ubahHarga,
                    label = stringResource(R.string.label_harga),
                    pesanError = ui.errors["harga"],
                    jenisKeyboard = KeyboardType.Number
                )
                KolomPilihan(
                    nilai = ui.daftarKategori.firstOrNull { it.id == ui.kategoriId }?.nama ?: "",
                    label = stringResource(R.string.label_kategori),
                    pilihan = ui.daftarKategori.map { it.nama },
                    onPilih = { indeks -> viewModel.pilihKategori(ui.daftarKategori[indeks].id) },
                    pesanError = ui.errors["kategori_id"]
                )
                // TAMBAHAN 1: pesan dan Coba Lagi bila daftar kategori gagal dimuat
                ui.pesanKategori?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = viewModel::muatKategori) {
                        Text(stringResource(R.string.tombol_coba_lagi))
                    }
                }
                KolomPilihan(
                    nilai = ui.kondisi,
                    label = stringResource(R.string.label_kondisi),
                    pilihan = DAFTAR_KONDISI,
                    onPilih = { indeks -> viewModel.pilihKondisi(DAFTAR_KONDISI[indeks]) },
                    pesanError = ui.errors["kondisi"]
                )
                KolomIsian(
                    nilai = ui.deskripsi,
                    onNilaiBerubah = viewModel::ubahDeskripsi,
                    label = stringResource(R.string.label_deskripsi),
                    pesanError = ui.errors["deskripsi"],
                    aksiIme = ImeAction.Default,
                    banyakBaris = true
                )

                ui.pesanGagal?.let { pesan ->
                    Text(
                        text = pesan,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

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
            }
        }
    }

    // REQ-BRG-06: konfirmasi sebelum menyimpan perubahan
    if (ui.konfirmasiUbah) {
        AlertDialog(
            onDismissRequest = viewModel::batalUbah,
            title = { Text(stringResource(R.string.konfirmasi_ubah_judul)) },
            text = { Text(stringResource(R.string.konfirmasi_ubah_barang)) },
            confirmButton = {
                TextButton(onClick = viewModel::konfirmasiUbah) {
                    Text(stringResource(R.string.tombol_simpan))
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::batalUbah) {
                    Text(stringResource(R.string.tombol_batal))
                }
            }
        )
    }
}