package com.example.operkos.view

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.PenyediaViewModel
import com.example.operkos.viewmodel.RegisterViewModel

@Composable
fun HalamanRegister(
    onRegisterBerhasil: () -> Unit,
    onKeLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState
    val context = LocalContext.current
    val pesanBerhasil = stringResource(R.string.pesan_register_berhasil)

    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) {
            Toast.makeText(context, pesanBerhasil, Toast.LENGTH_SHORT).show()
            onRegisterBerhasil()
        }
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.padding_large)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TAMBAHAN 1: logo bulat OperKos, sedikit lebih kecil dari halaman Login
            LogoOperKos(ukuran = 72.dp)
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(
                text = stringResource(R.string.judul_buat_akun),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))

            KolomIsian(
                nilai = ui.nama,
                onNilaiBerubah = viewModel::ubahNama,
                label = stringResource(R.string.label_nama),
                pesanError = ui.errors["nama"]
            )
            KolomIsian(
                nilai = ui.email,
                onNilaiBerubah = viewModel::ubahEmail,
                label = stringResource(R.string.label_email),
                pesanError = ui.errors["email"],
                jenisKeyboard = KeyboardType.Email
            )
            KolomIsian(
                nilai = ui.noHp,
                onNilaiBerubah = viewModel::ubahNoHp,
                label = stringResource(R.string.label_no_hp),
                pesanError = ui.errors["no_hp"],
                jenisKeyboard = KeyboardType.Phone
            )
            KolomIsian(
                nilai = ui.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.label_password),
                pesanError = ui.errors["password"],
                jenisKeyboard = KeyboardType.Password,
                rahasia = true
            )
            KolomIsian(
                nilai = ui.konfirmasiPassword,
                onNilaiBerubah = viewModel::ubahKonfirmasiPassword,
                label = stringResource(R.string.label_konfirmasi_password),
                pesanError = ui.errors["konfirmasi_password"],
                jenisKeyboard = KeyboardType.Password,
                aksiIme = ImeAction.Done,
                rahasia = true
            )

            ui.pesanGagal?.let { pesan ->
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
                Text(
                    text = pesan,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Button(
                onClick = viewModel::register,
                enabled = !ui.sedangMemuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (ui.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.tombol_daftar))
                }
            }
            TextButton(onClick = onKeLogin) {
                Text(stringResource(R.string.teks_sudah_punya_akun))
            }
        }
    }
}