package com.example.operkos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.operkos.R
import com.example.operkos.viewmodel.LoginViewModel
import com.example.operkos.viewmodel.PenyediaViewModel

@Composable
fun HalamanLogin(
    onLoginBerhasil: () -> Unit,
    onKeRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val ui = viewModel.uiState

    LaunchedEffect(ui.berhasil) {
        if (ui.berhasil) onLoginBerhasil()
    }

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // TAMBAHAN 1: logo bulat OperKos di atas judul
            LogoOperKos()
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.slogan_login),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.jarak_bagian)))

            KolomIsian(
                nilai = ui.email,
                onNilaiBerubah = viewModel::ubahEmail,
                label = stringResource(R.string.label_email),
                pesanError = ui.errorEmail,
                jenisKeyboard = KeyboardType.Email
            )
            Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
            KolomIsian(
                nilai = ui.password,
                onNilaiBerubah = viewModel::ubahPassword,
                label = stringResource(R.string.label_password),
                pesanError = ui.errorPassword,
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
                onClick = viewModel::login,
                enabled = !ui.sedangMemuat,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (ui.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.tombol_masuk))
                }
            }
            TextButton(onClick = onKeRegister) {
                Text(stringResource(R.string.teks_belum_punya_akun))
            }
        }
    }
}