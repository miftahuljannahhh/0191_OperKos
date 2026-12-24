package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.Favorit
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.repositori.RepositoriFavorit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class UiFavorit(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Favorit> = emptyList(),
    val kataKunci: String = "",
    // Dialog ubah catatan (REQ-FAV-03)
    val favoritDiubah: Favorit? = null,
    val catatan: String = "",
    val errorCatatan: String? = null,
    val menyimpan: Boolean = false,
    // Dialog konfirmasi hapus (REQ-FAV-05)
    val favoritDihapus: Favorit? = null,
    val menghapus: Boolean = false,
    // Pesan singkat (snackbar)
    val pesan: String? = null
)

class FavoritViewModel(
    private val repositoriFavorit: RepositoriFavorit
) : ViewModel() {

    var uiState by mutableStateOf(UiFavorit())
        private set

    private var jobMuat: Job? = null

    // REQ-FAV-02: dipanggil setiap kali halaman tampil supaya status barang terbaru ikut tampil
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    // REQ-FAV-04: cari berdasarkan judul barang atau isi catatan
    fun ubahKataKunci(nilai: String) {
        uiState = uiState.copy(kataKunci = nilai)
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(400)
            muatData()
        }
    }

    private suspend fun muatData() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        uiState = when (val hasil = repositoriFavorit.daftar(uiState.kataKunci.trim())) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // ===== Ubah catatan (REQ-FAV-03) =====
    fun bukaUbahCatatan(favorit: Favorit) {
        uiState = uiState.copy(favoritDiubah = favorit, catatan = favorit.catatan ?: "", errorCatatan = null)
    }

    fun tutupUbahCatatan() {
        if (!uiState.menyimpan) uiState = uiState.copy(favoritDiubah = null)
    }

    fun ubahCatatan(nilai: String) {
        uiState = uiState.copy(catatan = nilai, errorCatatan = null)
    }

    fun simpanCatatan() {
        val favorit = uiState.favoritDiubah ?: return
        val catatan = uiState.catatan.trim()
        if (catatan.length > 200) {
            uiState = uiState.copy(errorCatatan = "Catatan maksimal 200 karakter")
            return
        }
        uiState = uiState.copy(menyimpan = true)
        viewModelScope.launch {
            when (val hasil = repositoriFavorit.ubahCatatan(favorit.id, catatan)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(menyimpan = false, favoritDiubah = null, pesan = "Catatan diperbarui.")
                    muatData()
                }
                is HasilApi.Gagal -> {
                    val errorCatatan = hasil.errors["catatan"]
                    uiState = if (errorCatatan != null) {
                        uiState.copy(menyimpan = false, errorCatatan = errorCatatan)
                    } else {
                        uiState.copy(menyimpan = false, favoritDiubah = null, pesan = hasil.pesan)
                    }
                }
            }
        }
    }

    // ===== Hapus favorit dengan konfirmasi (REQ-FAV-05) =====
    fun mintaHapus(favorit: Favorit) {
        uiState = uiState.copy(favoritDihapus = favorit)
    }

    fun batalHapus() {
        if (!uiState.menghapus) uiState = uiState.copy(favoritDihapus = null)
    }

    fun hapus() {
        val favorit = uiState.favoritDihapus ?: return
        uiState = uiState.copy(menghapus = true)
        viewModelScope.launch {
            when (val hasil = repositoriFavorit.hapus(favorit.id)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(menghapus = false, favoritDihapus = null, pesan = "Dihapus dari Favorit.")
                    muatData()
                }
                is HasilApi.Gagal -> {
                    uiState = uiState.copy(menghapus = false, favoritDihapus = null, pesan = hasil.pesan)
                }
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}