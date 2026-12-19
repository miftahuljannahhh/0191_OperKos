package com.example.operkos.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.operkos.R

// Bilah atas yang dipakai di semua halaman. Ikon Keluar tampil bila onKeluar diisi.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperKosTopAppBar(
    judul: String,
    modifier: Modifier = Modifier,
    onKeluar: (() -> Unit)? = null
) {
    TopAppBar(
        title = { Text(judul) },
        modifier = modifier,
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