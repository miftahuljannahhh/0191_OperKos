package com.example.operkos.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.DataBarang
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.Kategori
import com.example.operkos.repositori.PenyimpanFoto
import com.example.operkos.repositori.RepositoriBarang
import com.example.operkos.repositori.RepositoriKategori
import com.example.operkos.uicontroller.route.DestinasiFormBarang
import kotlinx.coroutines.launch
import java.io.File

// REQ-BRG-01: pilihan kondisi barang
val DAFTAR_KONDISI = listOf("Seperti Baru", "Bagus", "Layak Pakai")

data class UiFormBarang(
    val modeUbah: Boolean = false,
    // Memuat data lama (mode ubah)
    val memuat: Boolean = false,
    val pesanMuat: String? = null,
    // Isi form
    val judul: String = "",
    val harga: String = "",
    val kategoriId: Int? = null,
    val kondisi: String = "",
    val deskripsi: String = "",
    val fotoLamaUrl: String? = null,   // foto yang sudah ada di server (mode ubah)
    val fotoSalinan: File? = null,     // salinan foto di penyimpanan internal (REQ-FILE-01)
    val daftarKategori: List<Kategori> = emptyList(),
    val pesanKategori: String? = null, // TAMBAHAN 1: gagal memuat daftar kategori
    // Validasi dan proses simpan
    val errors: Map<String, String> = emptyMap(),
    val konfirmasiUbah: Boolean = false,
    val menyimpan: Boolean = false,
    val pesanGagal: String? = null,
    val berhasil: Boolean = false
)

class FormBarangViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoriBarang: RepositoriBarang,
    private val repositoriKategori: RepositoriKategori,
    private val penyimpanFoto: PenyimpanFoto
) : ViewModel() {

    // 0 = tambah barang baru, lebih dari 0 = ubah barang dengan id tersebut
    private val idBarang: Int = savedStateHandle.get<Int>(DestinasiFormBarang.idBarangArg) ?: 0

    var uiState by mutableStateOf(UiFormBarang(modeUbah = idBarang > 0))
        private set

    init {
        muatKategori()
        if (idBarang > 0) muatBarang()
    }

    // UBAH 1: kegagalan memuat kategori ditampilkan dan bisa dicoba lagi (SRS 4.4)
    fun muatKategori() {
        uiState = uiState.copy(pesanKategori = null)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriKategori.daftar()) {
                is HasilApi.Sukses -> uiState.copy(daftarKategori = hasil.data)
                is HasilApi.Gagal -> uiState.copy(pesanKategori = hasil.pesan)
            }
        }
    }

    // Mode ubah: isi form dengan data barang yang sudah ada
    fun muatBarang() {
        uiState = uiState.copy(memuat = true, pesanMuat = null)
        viewModelScope.launch {
            uiState = when (val hasil = repositoriBarang.detail(idBarang)) {
                is HasilApi.Sukses -> {
                    val barang = hasil.data
                    // REQ-BRG-06: barang Terjual tidak dapat diubah
                    if (barang.status == "Terjual") {
                        uiState.copy(memuat = false, pesanMuat = "Barang yang sudah Terjual tidak dapat diubah")
                    } else {
                        uiState.copy(
                            memuat = false,
                            judul = barang.judul,
                            harga = teksHarga(barang.harga),
                            kategoriId = barang.kategoriId,
                            kondisi = barang.kondisi,
                            deskripsi = barang.deskripsi,
                            fotoLamaUrl = barang.fotoUrl
                        )
                    }
                }
                is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
            }
        }
    }

    // 75000.0 -> "75000"
    private fun teksHarga(harga: Double): String =
        if (harga % 1.0 == 0.0) harga.toLong().toString() else harga.toString()

    // ===== Isian form =====
    fun ubahJudul(nilai: String) {
        uiState = uiState.copy(judul = nilai, errors = uiState.errors - "judul")
    }

    fun ubahHarga(nilai: String) {
        uiState = uiState.copy(harga = nilai, errors = uiState.errors - "harga")
    }

    fun pilihKategori(id: Int) {
        uiState = uiState.copy(kategoriId = id, errors = uiState.errors - "kategori_id")
    }

    fun pilihKondisi(kondisi: String) {
        uiState = uiState.copy(kondisi = kondisi, errors = uiState.errors - "kondisi")
    }

    fun ubahDeskripsi(nilai: String) {
        uiState = uiState.copy(deskripsi = nilai, errors = uiState.errors - "deskripsi")
    }

    // REQ-FILE-01: foto dari galeri disalin ke penyimpanan internal, pratinjau dari salinan
    fun pilihFoto(uri: Uri?) {
        if (uri == null) return // pengguna batal memilih foto
        viewModelScope.launch {
            when (val hasil = penyimpanFoto.salin(uri)) {
                is HasilApi.Sukses -> {
                    penyimpanFoto.hapus(uiState.fotoSalinan) // salinan sebelumnya tidak dipakai lagi
                    uiState = uiState.copy(fotoSalinan = hasil.data, errors = uiState.errors - "foto")
                }
                is HasilApi.Gagal -> uiState = uiState.copy(errors = uiState.errors + ("foto" to hasil.pesan))
            }
        }
    }

    // REQ-BRG-01: validasi sebelum dikirim
    private fun validasi(u: UiFormBarang): Map<String, String> {
        val e = mutableMapOf<String, String>()

        if (u.judul.trim().length !in 3..100) e["judul"] = "Judul 3-100 karakter"

        val harga = u.harga.trim()
        when {
            harga.isBlank() -> e["harga"] = "Harga wajib diisi"
            !Regex("^\\d+(\\.\\d{1,2})?$").matches(harga) -> e["harga"] = "Harga harus berupa angka"
            (harga.toDoubleOrNull() ?: 0.0) > 9999999999.99 -> e["harga"] = "Harga terlalu besar"
        }

        if (u.kategoriId == null) e["kategori_id"] = "Kategori wajib dipilih"
        if (u.kondisi !in DAFTAR_KONDISI) e["kondisi"] = "Kondisi wajib dipilih"

        val deskripsi = u.deskripsi.trim()
        when {
            deskripsi.isBlank() -> e["deskripsi"] = "Deskripsi wajib diisi"
            deskripsi.length > 1000 -> e["deskripsi"] = "Deskripsi maksimal 1000 karakter"
        }

        // Foto wajib saat menambah. Saat mengubah, foto lama dipakai bila tidak diganti.
        if (!u.modeUbah && u.fotoSalinan == null) e["foto"] = "Foto wajib dipilih"
        return e
    }

    fun simpan() {
        val errors = validasi(uiState)
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }
        // REQ-BRG-06: mengubah barang perlu konfirmasi
        if (uiState.modeUbah) {
            uiState = uiState.copy(konfirmasiUbah = true)
        } else {
            kirim()
        }
    }

    fun konfirmasiUbah() {
        uiState = uiState.copy(konfirmasiUbah = false)
        kirim()
    }

    fun batalUbah() {
        uiState = uiState.copy(konfirmasiUbah = false)
    }

    private fun kirim() {
        val u = uiState
        val kategoriId = u.kategoriId ?: return
        val data = DataBarang(
            judul = u.judul.trim(),
            harga = u.harga.trim(),
            kategoriId = kategoriId,
            kondisi = u.kondisi,
            deskripsi = u.deskripsi.trim()
        )
        val foto = u.fotoSalinan

        uiState = u.copy(menyimpan = true, pesanGagal = null)
        viewModelScope.launch {
            val hasil = when {
                u.modeUbah -> repositoriBarang.ubah(idBarang, data, foto)
                foto != null -> repositoriBarang.tambah(data, foto)
                else -> return@launch
            }
            uiState = when (hasil) {
                is HasilApi.Sukses -> {
                    // REQ-FILE-01: salinan dihapus setelah unggahan berhasil
                    penyimpanFoto.hapus(foto)
                    uiState.copy(menyimpan = false, fotoSalinan = null, berhasil = true)
                }
                // Galat per kolom dari server (misalnya "Kategori tidak valid") tampil di kolomnya
                is HasilApi.Gagal -> uiState.copy(
                    menyimpan = false,
                    errors = hasil.errors,
                    pesanGagal = if (hasil.errors.isEmpty()) hasil.pesan else null
                )
            }
        }
    }

    // REQ-FILE-01: salinan dihapus bila form ditutup atau dibatalkan
    override fun onCleared() {
        penyimpanFoto.hapus(uiState.fotoSalinan)
        super.onCleared()
    }
}