package com.example.operkos.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import com.example.operkos.R

// Bilah atas yang dipakai di semua halaman.
// Ikon Keluar tampil bila onKeluar diisi, tombol kembali tampil bila onKembali diisi.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperKosTopAppBar(
    judul: String,
    modifier: Modifier = Modifier,
    onKeluar: (() -> Unit)? = null,
    // TAMBAHAN 3: tombol kembali, misalnya di halaman form
    onKembali: (() -> Unit)? = null
) {
    TopAppBar(
        title = { Text(judul) },
        modifier = modifier,
        navigationIcon = {
            if (onKembali != null) {
                IconButton(onClick = onKembali) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.kembali)
                    )
                }
            }
        },
        actions = {
            if (onKeluar != null) {
                IconButton(onClick = onKeluar) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = stringResource(R.string.tombol_keluar)
                    )
                }
            }
        }
    )
}

// Halaman sementara untuk fitur yang belum dikerjakan
@Composable
fun HalamanSementara(
    judul: String,
    modifier: Modifier = Modifier,
    onKeluar: (() -> Unit)? = null
) {
    Scaffold(
        modifier = modifier,
        topBar = { OperKosTopAppBar(judul = judul, onKeluar = onKeluar) }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Text(stringResource(R.string.teks_segera_hadir))
        }
    }
}

// TAMBAHAN 1: kolom pencarian
@Composable
fun KolomCari(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        trailingIcon = if (nilai.isNotEmpty()) {
            {
                IconButton(onClick = { onNilaiBerubah("") }) {
                    Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.hapus_pencarian))
                }
            }
        } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}

// TAMBAHAN 2: tampilan memuat, gagal, dan data kosong (SRS 4.1)
@Composable
fun TampilanMemuat(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun TampilanGagal(
    pesan: String,
    onCobaLagi: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = pesan, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Button(onClick = onCobaLagi) { Text(stringResource(R.string.tombol_coba_lagi)) }
    }
}

@Composable
fun TampilanKosong(
    pesan: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}