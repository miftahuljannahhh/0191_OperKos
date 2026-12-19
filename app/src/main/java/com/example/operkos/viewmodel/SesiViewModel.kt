package com.example.operkos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.operkos.repositori.RepositoriAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface StatusSesi {
    data object Memuat : StatusSesi
    data object BelumMasuk : StatusSesi
    data class Masuk(val role: String) : StatusSesi
}

// Mengamati token di DataStore:
// - token ada saat aplikasi dibuka -> langsung masuk (REQ-AUTH-05)
// - token dihapus karena refresh gagal atau logout -> kembali ke Login (REQ-AUTH-04, REQ-AUTH-06)
class SesiViewModel(private val repositoriAuth: RepositoriAuth) : ViewModel() {

    val sesi: StateFlow<StatusSesi> =
        combine(repositoriAuth.sudahMasuk, repositoriAuth.role) { sudahMasuk, role ->
            if (sudahMasuk && role != null) StatusSesi.Masuk(role) else StatusSesi.BelumMasuk
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatusSesi.Memuat
        )

    fun logout() {
        viewModelScope.launch { repositoriAuth.logout() }
    }
}