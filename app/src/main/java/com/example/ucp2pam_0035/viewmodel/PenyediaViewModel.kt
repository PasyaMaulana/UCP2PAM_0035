package com.example.ucp2pam_0035.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.repositori.AplikasiTernak

// Mengambil objek AplikasiTernak dari CreationExtras
fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak

// Batas validasi form hewan dari res/values/integers.xml
fun CreationExtras.aturanHewan(): AturanHewan {
    val res = aplikasiTernak().resources
    return AturanHewan(hargaMaksimal = res.getInteger(R.integer.harga_maksimal).toLong())
}

// Factory yang dipakai setiap halaman saat memanggil viewModel()
object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { MainViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { LoginViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer {
            val aplikasi = aplikasiTernak()
            RegisterViewModel(
                repositoryAuth = aplikasi.container.repositoryAuth,
                minUsername = aplikasi.resources.getInteger(R.integer.username_min_length),
                minPassword = aplikasi.resources.getInteger(R.integer.password_min_length)
            )
        }
        initializer {
            HomeViewModel(
                aplikasiTernak().container.repositoryHewan,
                aplikasiTernak().container.repositoryAuth
            )
        }
        initializer { EntryViewModel(aplikasiTernak().container.repositoryHewan, aturanHewan()) }
        initializer {
            DetailViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoryHewan)
        }
        initializer {
            EditViewModel(
                createSavedStateHandle(),
                aplikasiTernak().container.repositoryHewan,
                aturanHewan()
            )
        }
    }
}
