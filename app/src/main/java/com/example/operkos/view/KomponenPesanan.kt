package com.example.operkos.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.modeldata.Pesanan

// Warna label status pesanan
@Composable
fun warnaStatusPesanan(status: String): Color = when (status) {
    "Diajukan" -> MaterialTheme.colorScheme.secondary
    "Disetujui" -> MaterialTheme.colorScheme.primary
    "Selesai" -> MaterialTheme.colorScheme.tertiary
    else -> MaterialTheme.colorScheme.error // Dibatalkan
}

// Kartu pesanan untuk tab Pesanan Saya dan Pesanan Masuk
@Composable
fun KartuPesanan(
    pesanan: Pesanan,
    sebagaiPenjual: Boolean,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier
) {
    KartuPutih(onKlik = onKlik, modifier = modifier.fillMaxWidth()) { // UBAH 2: kartu gaya modern
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = urlFoto(pesanan.fotoUrl),
                contentDescription = pesanan.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pesanan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatRupiah(pesanan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                // Pesanan Masuk menampilkan nama pembeli, Pesanan Saya menampilkan nama penjual
                Text(
                    text = if (sebagaiPenjual) stringResource(R.string.label_pembeli_nama, pesanan.pembeli)
                    else stringResource(R.string.label_penjual_nama, pesanan.penjual),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatTanggal(pesanan.tanggal),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            Text(
                text = pesanan.status,
                style = MaterialTheme.typography.labelMedium,
                color = warnaStatusPesanan(pesanan.status)
            )
        }
    }
}