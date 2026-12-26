package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Kategori
import com.example.operkos.repositori.RepositoriBarang
import com.example.operkos.repositori.RepositoriKategori
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class UiKatalog(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Barang> = emptyList(),
    val kataKunci: String = "",
    val daftarKategori: List<Kategori> = emptyList(),
    val kategoriDipilih: Int? = null // null = semua kategori
)

class KatalogViewModel(
    private val repositoriBarang: RepositoriBarang,
    private val repositoriKategori: RepositoriKategori
) : ViewModel() {

    var uiState by mutableStateOf(UiKatalog())
        private set

    private var jobMuat: Job? = null

    // Client boleh membaca daftar kategori untuk filter (REQ-KAT-02)
    private fun muatKategori() {
        viewModelScope.launch {
            val hasil = repositoriKategori.daftar()
            if (hasil is HasilApi.Sukses) {
                uiState = uiState.copy(daftarKategori = hasil.data)
            }
        }
    }

    // UBAH 1: dipanggil halaman Beranda, kategori ikut dimuat ulang (termasuk saat Coba Lagi)
    fun muat() {
        muatKategori()
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    // REQ-BRG-05: cari berdasarkan kata kunci pada judul dan deskripsi
    fun ubahKataKunci(nilai: String) {
        uiState = uiState.copy(kataKunci = nilai)
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(400)
            muatData()
        }
    }

    // REQ-BRG-05: filter kategori
    fun pilihKategori(id: Int?) {
        uiState = uiState.copy(kategoriDipilih = id)
        muat()
    }

    private suspend fun muatData() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        val hasil = repositoriBarang.katalog(uiState.kataKunci.trim(), uiState.kategoriDipilih)
        uiState = when (hasil) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }
}