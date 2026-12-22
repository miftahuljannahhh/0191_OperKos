package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.Barang
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.repositori.PenyimpanToken
import com.example.operkos.repositori.RepositoriBarang
import com.example.operkos.repositori.RepositoriPesanan
import com.example.operkos.uicontroller.route.DestinasiDetailBarang
import kotlinx.coroutines.launch

data class UiDetailBarang(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val barang: Barang? = null,
    val milikSendiri: Boolean = false,
    // Dialog ajukan pesanan
    val dialogPesan: Boolean = false,
    val catatan: String = "",
    val errorCatatan: String? = null,
    val mengirim: Boolean = false,
    // Pesan singkat (snackbar)
    val pesan: String? = null
)

class DetailBarangViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriBarang: RepositoriBarang,
    private val repositoriPesanan: RepositoriPesanan,
    private val penyimpanToken: PenyimpanToken
) : ViewModel() {

    private val idBarang: Int = savedStateHandle.get<Int>(DestinasiDetailBarang.idBarangArg) ?: 0

    var uiState by mutableStateOf(UiDetailBarang())
        private set

    init {
        muat()
    }

    // REQ-BRG-04: tampilkan detail barang
    fun muat() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        viewModelScope.launch {
            val idSaya = penyimpanToken.ambilIdPengguna()
            uiState = when (val hasil = repositoriBarang.detail(idBarang)) {
                is HasilApi.Sukses -> uiState.copy(
                    memuat = false,
                    barang = hasil.data,
                    milikSendiri = hasil.data.penjualId == idSaya
                )
                is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
            }
        }
    }

    // ===== Ajukan pesanan (REQ-PSN-01) =====
    fun bukaDialogPesan() {
        uiState = uiState.copy(dialogPesan = true, catatan = "", errorCatatan = null)
    }

    fun tutupDialogPesan() {
        if (!uiState.mengirim) uiState = uiState.copy(dialogPesan = false)
    }

    fun ubahCatatan(nilai: String) {
        uiState = uiState.copy(catatan = nilai, errorCatatan = null)
    }

    fun kirimPesanan() {
        val catatan = uiState.catatan.trim()
        if (catatan.length > 300) {
            uiState = uiState.copy(errorCatatan = "Catatan maksimal 300 karakter")
            return
        }
        uiState = uiState.copy(mengirim = true)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriPesanan.buat(idBarang, catatan)) {
                is HasilApi.Sukses -> uiState.copy(
                    mengirim = false,
                    dialogPesan = false,
                    pesan = "Pesanan diajukan. Lihat statusnya di menu Pesanan."
                )
                is HasilApi.Gagal -> {
                    val errorCatatan = hasil.errors["catatan"]
                    if (errorCatatan != null) {
                        uiState.copy(mengirim = false, errorCatatan = errorCatatan)
                    } else {
                        // Misalnya "Kamu sudah memiliki pesanan aktif untuk barang ini" atau "Barang sudah terjual"
                        uiState.copy(mengirim = false, dialogPesan = false, pesan = hasil.pesan)
                    }
                }
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}