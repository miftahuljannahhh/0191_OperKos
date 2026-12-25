package com.example.operkos.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Kategori
import com.example.operkos.repositori.RepositoriKategori
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class UiKategori(
    // Daftar dan pencarian
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Kategori> = emptyList(),
    val kataKunci: String = "",
    // Form tambah / ubah (idDiubah null = tambah)
    val formTerbuka: Boolean = false,
    val idDiubah: Int? = null,
    val namaForm: String = "",
    val errorNama: String? = null,
    val menyimpan: Boolean = false,
    // TAMBAHAN 1: dialog konfirmasi sebelum menyimpan perubahan kategori (REQ-KAT-04)
    val konfirmasiUbah: Boolean = false,
    // Dialog konfirmasi hapus
    val kategoriDihapus: Kategori? = null,
    // Pesan singkat (snackbar)
    val pesan: String? = null
)

class KategoriViewModel(private val repositoriKategori: RepositoriKategori) : ViewModel() {

    var uiState by mutableStateOf(UiKategori())
        private set

    private var jobMuat: Job? = null

    init {
        muat()
    }

    // ===== Read & Search (REQ-KAT-02, REQ-KAT-03) =====
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    fun ubahKataKunci(nilai: String) {
        uiState = uiState.copy(kataKunci = nilai)
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch {
            delay(400) // tunggu pengguna selesai mengetik
            muatData()
        }
    }

    private suspend fun muatData() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        uiState = when (val hasil = repositoriKategori.daftar(uiState.kataKunci.trim())) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // ===== Create & Update (REQ-KAT-01, REQ-KAT-04) =====
    fun bukaFormTambah() {
        uiState = uiState.copy(formTerbuka = true, idDiubah = null, namaForm = "", errorNama = null)
    }

    fun bukaFormUbah(kategori: Kategori) {
        uiState = uiState.copy(formTerbuka = true, idDiubah = kategori.id, namaForm = kategori.nama, errorNama = null)
    }

    fun tutupForm() {
        uiState = uiState.copy(formTerbuka = false)
    }

    fun ubahNamaForm(nilai: String) {
        uiState = uiState.copy(namaForm = nilai, errorNama = null)
    }

    fun simpanForm() {
        val nama = uiState.namaForm.trim()
        if (nama.length !in 3..50) {
            uiState = uiState.copy(errorNama = "Nama kategori 3-50 karakter")
            return
        }
        // TAMBAHAN 2: mengubah kategori perlu konfirmasi dulu, menambah langsung disimpan
        if (uiState.idDiubah != null) {
            uiState = uiState.copy(konfirmasiUbah = true)
        } else {
            kirimForm()
        }
    }

    // TAMBAHAN 3: jawaban dialog konfirmasi ubah
    fun lanjutUbah() {
        uiState = uiState.copy(konfirmasiUbah = false)
        kirimForm()
    }

    fun batalUbah() {
        uiState = uiState.copy(konfirmasiUbah = false)
    }

    // UBAH 1: proses kirim dipisah supaya bisa dipanggil setelah konfirmasi
    private fun kirimForm() {
        val nama = uiState.namaForm.trim()
        val id = uiState.idDiubah
        uiState = uiState.copy(menyimpan = true)
        viewModelScope.launch {
            val hasil = if (id == null) repositoriKategori.tambah(nama) else repositoriKategori.ubah(id, nama)
            when (hasil) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(
                        menyimpan = false,
                        formTerbuka = false,
                        pesan = if (id == null) "Kategori ditambahkan" else "Kategori diperbarui"
                    )
                    muatData()
                }
                // Misalnya "Kategori sudah ada"
                is HasilApi.Gagal -> uiState = uiState.copy(
                    menyimpan = false,
                    errorNama = hasil.errors["nama"] ?: hasil.pesan
                )
            }
        }
    }

    // ===== Delete (REQ-KAT-04) =====
    fun mintaHapus(kategori: Kategori) {
        uiState = uiState.copy(kategoriDihapus = kategori)
    }

    fun batalHapus() {
        uiState = uiState.copy(kategoriDihapus = null)
    }

    fun konfirmasiHapus() {
        val kategori = uiState.kategoriDihapus ?: return
        uiState = uiState.copy(kategoriDihapus = null)
        viewModelScope.launch {
            when (val hasil = repositoriKategori.hapus(kategori.id)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(pesan = "Kategori dihapus")
                    muatData()
                }
                // Misalnya "Kategori masih dipakai barang"
                is HasilApi.Gagal -> uiState = uiState.copy(pesan = hasil.pesan)
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}