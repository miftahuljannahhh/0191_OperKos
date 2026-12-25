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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.operkos.R
import com.example.operkos.modeldata.Barang

// Kartu barang untuk Katalog (dan nanti Barang Saya). Foto memakai AsyncImage (REQ-BRG-02).
@Composable
fun KartuBarang(
    barang: Barang,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    tampilkanPenjual: Boolean = true,
    tampilkanStatus: Boolean = false
) {
    KartuPutih(onKlik = onKlik, modifier = modifier.fillMaxWidth()) { // UBAH 2: kartu gaya modern
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_small)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = urlFoto(barang.fotoUrl),
                contentDescription = barang.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_medium)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = barang.judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatRupiah(barang.harga),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${barang.kategori} • ${barang.kondisi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (tampilkanPenjual) {
                    Text(
                        text = stringResource(R.string.dijual_oleh, barang.penjual),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (tampilkanStatus) {
                    Text(
                        text = barang.status,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (barang.status == "Terjual") MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    }
}