package com.example.operkos.view

// TAMBAHAN 4: impor untuk gaya modern, logo, label status, dan ikon tampilan kosong
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
        // UBAH 1: gaya modern, judul besar dan tebal di atas latar terang
        title = {
            Text(
                text = judul,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        modifier = modifier,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background
        ),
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
    // UBAH 3: kolom cari berbentuk pil berlatar abu muda tanpa garis tepi
    TextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        modifier = modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.padding_small)),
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
        shape = RoundedCornerShape(50),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        ),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
    )
}

// TAMBAHAN 8: kartu putih bersudut bulat dengan garis tipis, dipakai semua daftar
@Composable
fun KartuPutih(
    modifier: Modifier = Modifier,
    onKlik: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bentuk = RoundedCornerShape(16.dp)
    val warna = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest)
    val garis = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    if (onKlik != null) {
        Card(onClick = onKlik, modifier = modifier, shape = bentuk, colors = warna, border = garis, content = content)
    } else {
        Card(modifier = modifier, shape = bentuk, colors = warna, border = garis, content = content)
    }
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

// UBAH 2: tampilan kosong diberi ikon supaya halaman tidak terlihat sepi
@Composable
fun TampilanKosong(
    pesan: String,
    modifier: Modifier = Modifier,
    ikon: ImageVector = Icons.Outlined.Inbox
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(dimensionResource(R.dimen.padding_large)),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
        )
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// TAMBAHAN 5: label status berbentuk pil dengan latar lembut, misalnya Tersedia atau Terjual
@Composable
fun LabelStatus(
    teks: String,
    warna: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = warna.copy(alpha = 0.14f)
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
            color = warna,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
        )
    }
}

// TAMBAHAN 6: warna status barang, Terjual merah dan Tersedia hijau tosca
@Composable
fun warnaStatusBarang(status: String): Color =
    if (status == "Terjual") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary

// TAMBAHAN 7: logo bulat OperKos untuk halaman Login dan Register
@Composable
fun LogoOperKos(
    modifier: Modifier = Modifier,
    ukuran: Dp = 96.dp
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Storefront,
            contentDescription = null,
            modifier = Modifier.size(ukuran / 2),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}