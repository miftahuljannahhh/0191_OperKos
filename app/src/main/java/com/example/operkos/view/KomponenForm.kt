package com.example.operkos.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.operkos.R

// Kolom isian yang dipakai ulang di Login, Register, dan form lain
@Composable
fun KolomIsian(
    nilai: String,
    onNilaiBerubah: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    pesanError: String? = null,
    jenisKeyboard: KeyboardType = KeyboardType.Text,
    aksiIme: ImeAction = ImeAction.Next,
    rahasia: Boolean = false,
    // TAMBAHAN 1: kolom beberapa baris, misalnya deskripsi
    banyakBaris: Boolean = false
) {
    var tampilkan by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        singleLine = !banyakBaris,
        minLines = if (banyakBaris) 3 else 1,
        isError = pesanError != null,
        supportingText = pesanError?.let { pesan -> { Text(pesan) } },
        keyboardOptions = KeyboardOptions(keyboardType = jenisKeyboard, imeAction = aksiIme),
        visualTransformation = if (rahasia && !tampilkan) PasswordVisualTransformation() else VisualTransformation.None,
        trailingIcon = if (rahasia) {
            {
                IconButton(onClick = { tampilkan = !tampilkan }) {
                    Icon(
                        imageVector = if (tampilkan) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = stringResource(
                            if (tampilkan) R.string.sembunyikan_password else R.string.lihat_password
                        )
                    )
                }
            }
        } else null,
        modifier = modifier.fillMaxWidth()
    )
}

// TAMBAHAN 2: kolom pilihan (dropdown), dipakai untuk kategori dan kondisi
@Composable
fun KolomPilihan(
    nilai: String,
    label: String,
    pilihan: List<String>,
    onPilih: (Int) -> Unit,
    modifier: Modifier = Modifier,
    pesanError: String? = null
) {
    var terbuka by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = nilai,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, contentDescription = null) },
            isError = pesanError != null,
            supportingText = pesanError?.let { pesan -> { Text(pesan) } },
            modifier = Modifier.fillMaxWidth()
        )
        // Lapisan transparan supaya seluruh kolom bisa diklik untuk membuka pilihan
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { terbuka = true }
        )
        DropdownMenu(expanded = terbuka, onDismissRequest = { terbuka = false }) {
            pilihan.forEachIndexed { indeks, teks ->
                DropdownMenuItem(
                    text = { Text(teks) },
                    onClick = {
                        terbuka = false
                        onPilih(indeks)
                    }
                )
            }
        }
    }
}