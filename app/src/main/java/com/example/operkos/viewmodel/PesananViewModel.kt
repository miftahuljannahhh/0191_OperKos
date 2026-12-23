package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Pesanan
import com.example.operkos.repositori.EksporRiwayat
import com.example.operkos.repositori.HasilEkspor
import com.example.operkos.repositori.RepositoriPesanan
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Nilai ?tipe= pada GET /api/pesanan
const val TIPE_PESANAN_SAYA = "saya"   // sebagai pembeli
const val TIPE_PESANAN_MASUK = "masuk" // sebagai penjual

// Status pesanan: Diajukan -> Disetujui -> Selesai, atau Dibatalkan (SRS 3.5.1)
val DAFTAR_STATUS_PESANAN = listOf("Diajukan", "Disetujui", "Selesai", "Dibatalkan")

data class UiPesanan(
    val tipe: String = TIPE_PESANAN_SAYA,
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Pesanan> = emptyList(),
    val kataKunci: String = "",
    val statusDipilih: String? = null, // null = semua status
    // TAMBAHAN 1: ekspor riwayat (REQ-FILE-02, REQ-FILE-03)
    val mengekspor: Boolean = false,
    val hasilEkspor: HasilEkspor? = null,
    val pesan: String? = null
)

class PesananViewModel(
    private val repositoriPesanan: RepositoriPesanan,
    // TAMBAHAN 2: ekspor riwayat
    private val eksporRiwayat: EksporRiwayat
) : ViewModel() {

    var uiState by mutableStateOf(UiPesanan())
        private set

    private var jobMuat: Job? = null

    // Dipanggil setiap kali halaman tampil, supaya status terbaru ikut tampil
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    // REQ-PSN-02: tab Pesanan Saya dan Pesanan Masuk
    fun pilihTipe(tipe: String) {
        if (tipe == uiState.tipe) return
        uiState = uiState.copy(tipe = tipe, daftar = emptyList())
        muat()
    }

    // REQ-PSN-05: cari berdasarkan nama barang
    fun ubahKataKunci(nilai: String) {
        uiState = uiState.copy(kataKunci = nilai)
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(400)
            muatData()
        }
    }

    // REQ-PSN-05: saring berdasarkan status
    fun pilihStatus(status: String?) {
        uiState = uiState.copy(statusDipilih = status)
        muat()
    }

    private suspend fun muatData() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        val hasil = repositoriPesanan.daftar(uiState.tipe, uiState.kataKunci.trim(), uiState.statusDipilih)
        uiState = when (hasil) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // TAMBAHAN 3: tulis riwayat ke CSV lalu tampilkan isinya.
    // Bila kosong atau gagal, hanya tampil pesan tanpa menutup layar (REQ-FILE-03).
    fun ekspor() {
        if (uiState.mengekspor) return
        uiState = uiState.copy(mengekspor = true)
        viewModelScope.launch {
            uiState = when (val hasil = eksporRiwayat.ekspor()) {
                is HasilApi.Sukses -> uiState.copy(mengekspor = false, hasilEkspor = hasil.data)
                is HasilApi.Gagal -> uiState.copy(mengekspor = false, pesan = hasil.pesan)
            }
        }
    }

    fun tutupHasilEkspor() {
        uiState = uiState.copy(hasilEkspor = null)
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}