package com.example.operkos.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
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
        initializer { BarangSayaViewModel(aplikasiOperKos().container.repositoriBarang) }
        initializer {
            FormBarangViewModel(
                createSavedStateHandle(),
                aplikasiOperKos().container.repositoriBarang,
                aplikasiOperKos().container.repositoriKategori,
                aplikasiOperKos().container.penyimpanFoto
            )
        }
        initializer {
            DetailBarangViewModel(
                createSavedStateHandle(),
                aplikasiOperKos().container.repositoriBarang,
                aplikasiOperKos().container.repositoriPesanan,
                aplikasiOperKos().container.penyimpanToken,
                // TAMBAHAN 1: favorit di detail barang
                aplikasiOperKos().container.repositoriFavorit
            )
        }
        // UBAH 1: PesananViewModel juga menerima ekspor riwayat
        initializer {
            PesananViewModel(
                aplikasiOperKos().container.repositoriPesanan,
                aplikasiOperKos().container.eksporRiwayat
            )
        }
        initializer {
            DetailPesananViewModel(
                createSavedStateHandle(),
                aplikasiOperKos().container.repositoriPesanan,
                aplikasiOperKos().container.penyimpanToken
            )
        }
        // TAMBAHAN 2: halaman Favorit
        initializer { FavoritViewModel(aplikasiOperKos().container.repositoriFavorit) }
        // TAMBAHAN 3: kelola pengguna untuk Admin
        initializer {
            KelolaAkunViewModel(
                aplikasiOperKos().container.repositoriAkun,
                aplikasiOperKos().container.penyimpanToken
            )
        }
    }
}

fun CreationExtras.aplikasiOperKos(): AplikasiOperKos =
    (this[AndroidViewModelFactory.APPLICATION_KEY] as AplikasiOperKos)