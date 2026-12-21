package com.example.operkos.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.operkos.repositori.AplikasiOperKos

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiOperKos().container.repositoriAuth) }
        initializer { RegisterViewModel(aplikasiOperKos().container.repositoriAuth) }
        initializer { SesiViewModel(aplikasiOperKos().container.repositoriAuth) }
        initializer { ProfilViewModel(aplikasiOperKos().container.repositoriProfil) }
        initializer { KategoriViewModel(aplikasiOperKos().container.repositoriKategori) }
        initializer {
            KatalogViewModel(
                aplikasiOperKos().container.repositoriBarang,
                aplikasiOperKos().container.repositoriKategori
            )
        }
        // TAMBAHAN 6: ViewModel Barang Saya
        initializer { BarangSayaViewModel(aplikasiOperKos().container.repositoriBarang) }
    }
}

fun CreationExtras.aplikasiOperKos(): AplikasiOperKos =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AplikasiOperKos)