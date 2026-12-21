package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.repositori.RepositoriBarang
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class UiBarangSaya(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Barang> = emptyList(),
    val kataKunci: String = "",
    val barangDihapus: Barang? = null,
    val pesan: String? = null
)

class BarangSayaViewModel(private val repositoriBarang: RepositoriBarang) : ViewModel() {

    var uiState by mutableStateOf(UiBarangSaya())
        private set

    private var jobMuat: Job? = null

    // REQ-BRG-03: semua barang milik sendiri. Dipanggil setiap kali halaman tampil,
    // supaya data terbaru (misalnya setelah tambah atau ubah barang) ikut tampil.
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    // REQ-BRG-05: cari berdasarkan kata kunci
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
        uiState = when (val hasil = repositoriBarang.barangSaya(uiState.kataKunci.trim(), null)) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // ===== Delete (REQ-BRG-06) =====
    fun mintaHapus(barang: Barang) {
        uiState = uiState.copy(barangDihapus = barang)
    }

    fun batalHapus() {
        uiState = uiState.copy(barangDihapus = null)
    }

    fun konfirmasiHapus() {
        val barang = uiState.barangDihapus ?: return
        uiState = uiState.copy(barangDihapus = null)
        viewModelScope.launch {
            when (val hasil = repositoriBarang.hapus(barang.id)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(pesan = "Barang dihapus")
                    muatData()
                }
                // Misalnya "Barang masih memiliki pesanan aktif"
                is HasilApi.Gagal -> uiState = uiState.copy(pesan = hasil.pesan)
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}