package com.example.operkos.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.modeldata.Akun
import com.example.operkos.modeldata.HasilApi
import com.example.operkos.modeldata.TambahAkunRequest
import com.example.operkos.modeldata.UbahAkunRequest
import com.example.operkos.repositori.PenyimpanToken
import com.example.operkos.repositori.RepositoriAkun
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Pilihan peran sesuai SRS 2.3
val DAFTAR_PERAN = listOf("CLIENT", "ADMIN")

// Isi form tambah / ubah akun. idDiubah = null berarti tambah akun baru.
data class FormAkun(
    val idDiubah: Int? = null,
    val nama: String = "",
    val email: String = "",
    val noHp: String = "",
    val password: String = "",
    val role: String = "CLIENT",
    val aktif: Boolean = true,
    // TAMBAHAN 2: status sebelum diubah, untuk tahu apakah perlu konfirmasi
    val aktifAwal: Boolean = true
)

data class UiKelolaAkun(
    val memuat: Boolean = true,
    val pesanMuat: String? = null,
    val daftar: List<Akun> = emptyList(),
    val kataKunci: String = "",
    val idSaya: Int? = null,
    // Dialog form (REQ-USR-02, REQ-USR-03)
    val form: FormAkun? = null,
    val errors: Map<String, String> = emptyMap(),
    val menyimpan: Boolean = false,
    // TAMBAHAN 3: dialog konfirmasi ubah status akun (SRS 5.2)
    val konfirmasiStatus: Boolean = false,
    // Dialog konfirmasi hapus (REQ-USR-04)
    val akunDihapus: Akun? = null,
    val menghapus: Boolean = false,
    // Pesan singkat (snackbar)
    val pesan: String? = null
)

class KelolaAkunViewModel(
    private val repositoriAkun: RepositoriAkun,
    private val penyimpanToken: PenyimpanToken
) : ViewModel() {

    var uiState by mutableStateOf(UiKelolaAkun())
        private set

    private var jobMuat: Job? = null

    init {
        viewModelScope.launch {
            uiState = uiState.copy(idSaya = penyimpanToken.ambilIdPengguna())
        }
        muat()
    }

    // REQ-USR-01: daftar akun
    fun muat() {
        jobMuat?.cancel()
        jobMuat = viewModelScope.launch { muatData() }
    }

    // REQ-USR-06: cari berdasarkan nama atau email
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
        uiState = when (val hasil = repositoriAkun.daftar(uiState.kataKunci.trim())) {
            is HasilApi.Sukses -> uiState.copy(memuat = false, daftar = hasil.data)
            is HasilApi.Gagal -> uiState.copy(memuat = false, pesanMuat = hasil.pesan)
        }
    }

    // Akun milik Admin yang sedang login: peran dan status tidak boleh diubah (REQ-USR-03)
    fun akunSendiri(id: Int?): Boolean = id != null && id == uiState.idSaya

    // ===== Form tambah / ubah =====
    fun bukaFormTambah() {
        uiState = uiState.copy(form = FormAkun(), errors = emptyMap())
    }

    fun bukaFormUbah(akun: Akun) {
        uiState = uiState.copy(
            form = FormAkun(
                idDiubah = akun.id,
                nama = akun.nama,
                email = akun.email,
                noHp = akun.noHp ?: "", // UBAH 1: nomor HP bisa kosong
                role = akun.role,
                aktif = akun.aktif,
                aktifAwal = akun.aktif
            ),
            errors = emptyMap()
        )
    }

    fun tutupForm() {
        if (!uiState.menyimpan) uiState = uiState.copy(form = null)
    }

    private fun ubahForm(kolom: String, ubah: (FormAkun) -> FormAkun) {
        val form = uiState.form ?: return
        uiState = uiState.copy(form = ubah(form), errors = uiState.errors - kolom)
    }

    fun ubahNama(nilai: String) = ubahForm("nama") { it.copy(nama = nilai) }
    fun ubahEmail(nilai: String) = ubahForm("email") { it.copy(email = nilai) }
    fun ubahNoHp(nilai: String) = ubahForm("no_hp") { it.copy(noHp = nilai) }
    fun ubahPassword(nilai: String) = ubahForm("password") { it.copy(password = nilai) }
    fun pilihPeran(indeks: Int) = ubahForm("role") { it.copy(role = DAFTAR_PERAN[indeks]) }
    fun ubahAktif(nilai: Boolean) = ubahForm("aktif") { it.copy(aktif = nilai) }

    // REQ-USR-02: validasi sama seperti REQ-AUTH-01. Saat ubah, hanya nama yang dicek.
    private fun validasi(f: FormAkun): Map<String, String> {
        val e = mutableMapOf<String, String>()
        val nama = f.nama.trim()
        when {
            nama.isBlank() -> e["nama"] = "Nama wajib diisi"
            nama.length > 100 -> e["nama"] = "Nama maksimal 100 karakter"
        }
        if (f.idDiubah == null) {
            val email = f.email.trim()
            when {
                email.isBlank() -> e["email"] = "Email wajib diisi"
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> e["email"] = "Format email tidak valid"
            }
            when {
                f.noHp.isBlank() -> e["no_hp"] = "Nomor HP wajib diisi"
                !Regex("^\\d{10,15}$").matches(f.noHp.trim()) -> e["no_hp"] = "Nomor HP harus berupa angka 10-15 digit"
            }
            when {
                f.password.isBlank() -> e["password"] = "Password wajib diisi"
                f.password.length < 8 -> e["password"] = "Password minimal 8 karakter"
            }
        }
        return e
    }

    fun simpanForm() {
        val f = uiState.form ?: return
        val errors = validasi(f)
        if (errors.isNotEmpty()) {
            uiState = uiState.copy(errors = errors)
            return
        }
        // TAMBAHAN 4: SRS 5.2, mengaktifkan atau menonaktifkan akun perlu konfirmasi dulu
        if (f.idDiubah != null && f.aktif != f.aktifAwal) {
            uiState = uiState.copy(konfirmasiStatus = true)
            return
        }
        kirimForm()
    }

    // TAMBAHAN 5: jawaban dialog konfirmasi ubah status akun
    fun lanjutUbahStatus() {
        uiState = uiState.copy(konfirmasiStatus = false)
        kirimForm()
    }

    fun batalUbahStatus() {
        uiState = uiState.copy(konfirmasiStatus = false)
    }

    // UBAH 2: proses kirim dipisah supaya bisa dipanggil setelah konfirmasi
    private fun kirimForm() {
        val f = uiState.form ?: return
        uiState = uiState.copy(menyimpan = true)
        viewModelScope.launch {
            val idDiubah = f.idDiubah
            val hasil = if (idDiubah == null) {
                repositoriAkun.tambah(
                    TambahAkunRequest(f.nama.trim(), f.email.trim(), f.noHp.trim(), f.password, f.role)
                )
            } else {
                repositoriAkun.ubah(idDiubah, UbahAkunRequest(f.nama.trim(), f.role, f.aktif))
            }
            when (hasil) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(
                        menyimpan = false,
                        form = null,
                        pesan = if (idDiubah == null) "Akun ditambahkan." else "Akun diperbarui."
                    )
                    muatData()
                }
                is HasilApi.Gagal -> {
                    uiState = if (hasil.errors.isNotEmpty()) {
                        // Galat per kolom, misalnya "Email sudah terdaftar"
                        uiState.copy(menyimpan = false, errors = hasil.errors)
                    } else {
                        uiState.copy(menyimpan = false, form = null, pesan = hasil.pesan)
                    }
                }
            }
        }
    }

    // ===== Hapus akun dengan konfirmasi (REQ-USR-04) =====
    fun mintaHapus(akun: Akun) {
        uiState = uiState.copy(akunDihapus = akun)
    }

    fun batalHapus() {
        if (!uiState.menghapus) uiState = uiState.copy(akunDihapus = null)
    }

    fun hapus() {
        val akun = uiState.akunDihapus ?: return
        uiState = uiState.copy(menghapus = true)
        viewModelScope.launch {
            when (val hasil = repositoriAkun.hapus(akun.id)) {
                is HasilApi.Sukses -> {
                    uiState = uiState.copy(menghapus = false, akunDihapus = null, pesan = "Akun dihapus.")
                    muatData()
                }
                // Misalnya "Akun masih terlibat pesanan aktif"
                is HasilApi.Gagal -> {
                    uiState = uiState.copy(menghapus = false, akunDihapus = null, pesan = hasil.pesan)
                }
            }
        }
    }

    fun pesanDitampilkan() {
        uiState = uiState.copy(pesan = null)
    }
}