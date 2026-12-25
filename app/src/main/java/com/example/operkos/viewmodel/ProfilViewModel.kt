package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.repositori.RepositoriProfil
import kotlinx.coroutines.launch

data class UiProfil(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val email: String = "",
    val role: String = "",
    val nama: String = "",
    val noHp: String = "",
    val errors: Map<String, String> = emptyMap(),
    val menyimpan: Boolean = false,
    val pesanSimpan: String? = null,
    // TAMBAHAN 1: mode ubah. Data hanya bisa diedit setelah menekan Edit Profil.
    val modeUbah: Boolean = false,
    val namaAsli: String = "",
    val noHpAsli: String = ""
)

class ProfilViewModel(private val repositoriProfil: RepositoriProfil) : ViewModel() {

    var uiState by mutableStateOf(UiProfil())
        private set

    init {
        muat()
    }

    fun muat() {
        uiState = UiProfil(memuat = true)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriProfil.ambilProfil()) {
                is HasilApi.Sukses -> uiState.copy(
                    memuat = false,
                    email = hasil.data.email,
                    role = hasil.data.role,
                    nama = hasil.data.nama,
                    noHp = hasil.data.noHp,
                    namaAsli = hasil.data.nama,
                    noHpAsli = hasil.data.noHp
                )
                is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
            }
        }
    }

    // TAMBAHAN 2: masuk mode ubah
    fun mulaiUbah() {
        uiState = uiState.copy(modeUbah = true, errors = emptyMap())
    }

    // TAMBAHAN 3: batal ubah, data kembali seperti semula
    fun batalUbah() {
        if (uiState.menyimpan) return
        uiState = uiState.copy(
            modeUbah = false,
            nama = uiState.namaAsli,
            noHp = uiState.noHpAsli,
            errors = emptyMap()
        )
    }

    fun ubahNama(nilai: String) {
        uiState = uiState.copy(nama = nilai, errors = uiState.errors - "nama")
    }

    fun ubahNoHp(nilai: String) {
        uiState = uiState.copy(noHp = nilai, errors = uiState.errors - "no_hp")
    }

    // REQ-USR-05: validasi sama dengan register (nama wajib, nomor HP 10-15 digit)
    fun simpan() {
        val nama = uiState.nama.trim()
        val noHp = uiState.noHp.trim()
        val errors = mutableMapOf<String, String>()
        when {
            nama.isBlank() -> errors["nama"] = "Nama wajib diisi"
            nama.length > 100 -> errors["nama"] = "Nama maksimal 100 karakter"
        }
        when {
            noHp.isBlank() -> errors["no_hp"] = "Nomor HP wajib diisi"
            !Regex("^\\d{10,15}$").matches(noHp) -> errors["no_hp"] = "Nomor HP harus berupa angka 10-15 digit"
        }
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }

        uiState = uiState.copy(menyimpan = true)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriProfil.ubahProfil(nama, noHp)) {
                // UBAH 1: setelah tersimpan, kembali ke mode lihat
                is HasilApi.Sukses -> uiState.copy(
                    menyimpan = false,
                    modeUbah = false,
                    nama = hasil.data.nama,
                    noHp = hasil.data.noHp,
                    namaAsli = hasil.data.nama,
                    noHpAsli = hasil.data.noHp,
                    pesanSimpan = "Profil berhasil diperbarui"
                )
                is HasilApi.Gagal -> uiState.copy(
                    menyimpan = false,
                    errors = hasil.errors,
                    pesanSimpan = if (hasil.errors.isEmpty()) hasil.pesan else null
                )
            }
        }
    }

    fun pesanSimpanDitampilkan() {
        uiState = uiState.copy(pesanSimpan = null)
    }
}