package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Pesanan
import com.example.operkos.repositori.PenyimpanToken
import com.example.operkos.repositori.RepositoriPesanan
import com.example.operkos.uicontroller.route.DestinasiDetailPesanan
import kotlinx.coroutines.launch

data class UiDetailPesanan(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val pesanan: Pesanan? = null,
    val sebagaiPenjual: Boolean = false,
    // Dialog konfirmasi ubah status: berisi status baru yang akan dipilih
    val statusDikonfirmasi: String? = null,
    // Dialog konfirmasi hapus
    val konfirmasiHapus: Boolean = false,
    val memproses: Boolean = false,
    val pesan: String? = null,
    val dihapus: Boolean = false
)

class DetailPesananViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriPesanan: RepositoriPesanan,
    private val penyimpanToken: PenyimpanToken
) : ViewModel() {

    private val idPesanan: Int = savedStateHandle.get<Int>(DestinasiDetailPesanan.idPesananArg) ?: 0

    var uiState by mutableStateOf(UiDetailPesanan())
        private set

    init {
        muat()
    }

    // REQ-PSN-02: detail pesanan. Nomor HP pihak lawan hanya dikirim server saat Disetujui/Selesai.
    fun muat() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        viewModelScope.launch { muatData() }
    }

    private suspend fun muatData() {
        val idSaya = penyimpanToken.ambilIdPengguna()
        uiState = when (val hasil = repositoriPesanan.detail(idPesanan)) {
            is HasilApi.Sukses -> uiState.copy(
                memuat = false,
                pesanan = hasil.data,
                sebagaiPenjual = hasil.data.penjualId == idSaya
            )
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // REQ-PSN-03: status baru yang boleh dipilih pengguna ini
    fun pilihanStatus(): List<String> {
        val pesanan = uiState.pesanan ?: return emptyList()
        return if (uiState.sebagaiPenjual) {
            when (pesanan.status) {
                "Diajukan" -> listOf("Disetujui", "Dibatalkan")
                "Disetujui" -> listOf("Selesai", "Dibatalkan")
                else -> emptyList()
            }
        } else {
            when (pesanan.status) {
                "Diajukan", "Disetujui" -> listOf("Dibatalkan")
                else -> emptyList()
            }
        }
    }

    // REQ-PSN-06: pembeli dapat menghapus pesanan Selesai atau Dibatalkan
    fun bolehHapus(): Boolean {
        val pesanan = uiState.pesanan ?: return false
        return !uiState.sebagaiPenjual && pesanan.status in listOf("Selesai", "Dibatalkan")
    }

    // ===== Ubah status dengan konfirmasi =====
    fun mintaUbahStatus(status: String) {
        uiState = uiState.copy(statusDikonfirmasi = status)
    }

    fun batalUbahStatus() {
        uiState = uiState.copy(statusDikonfirmasi = null)
    }

    fun konfirmasiUbahStatus() {
        val status = uiState.statusDikonfirmasi ?: return
        uiState = uiState.copy(statusDikonfirmasi = null, memproses = true)
        viewModelScope.launch {
            when (val hasil = repositoriPesanan.ubahStatus(idPesanan, status)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(memproses = false, pesan = hasil.data.pesan)
                    muatData() // tampilkan status terbaru (dan nomor HP bila sudah Disetujui)
                }
                // Misalnya 409 "Perubahan status tidak diizinkan"
                is HasilApi.Gagal -> uiState = uiState.copy(memproses = false, pesan = hasil.pesan)
            }
        }
    }

    // ===== Hapus dengan konfirmasi =====
    fun mintaHapus() {
        uiState = uiState.copy(konfirmasiHapus = true)
    }

    fun batalHapus() {
        uiState = uiState.copy(konfirmasiHapus = false)
    }

    fun konfirmasiHapus() {
        uiState = uiState.copy(konfirmasiHapus = false, memproses = true)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriPesanan.hapus(idPesanan)) {
                is HasilApi.Sukses -> uiState.copy(memproses = false, dihapus = true)
                is HasilApi.Gagal -> uiState.copy(memproses = false, pesan = hasil.pesan)
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}