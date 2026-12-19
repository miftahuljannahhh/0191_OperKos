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
        // TAMBAHAN 3: ViewModel profil
        initializer { ProfilViewModel(aplikasiOperKos().container.repositoriProfil) }
    }
}

fun CreationExtras.aplikasiOperKos(): AplikasiOperKos =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AplikasiOperKos)