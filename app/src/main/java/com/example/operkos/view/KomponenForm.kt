package com.example.operkos.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
    rahasia: Boolean = false
) {
    var tampilkan by rememberSaveable { mutableStateOf(false) }

    OutlinedTextField(
        value = nilai,
        onValueChange = onNilaiBerubah,
        label = { Text(label) },
        singleLine = true,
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