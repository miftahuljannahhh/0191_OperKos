package com.example.operkos.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.operkos.repositori.AplikasiOperKos

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(aplikasiOperKos().container.repositoriAuth) }
        // TAMBAHAN 1: ViewModel register
        initializer { RegisterViewModel(aplikasiOperKos().container.repositoriAuth) }
    }
}

fun CreationExtras.aplikasiOperKos(): AplikasiOperKos =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AplikasiOperKos)