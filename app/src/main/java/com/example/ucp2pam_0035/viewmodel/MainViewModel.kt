package com.example.ucp2pam_0035.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0035.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Menyediakan status login untuk menentukan halaman awal
class MainViewModel(repositoryAuth: RepositoryAuth) : ViewModel() {
    // Bernilai null saat masih membaca DataStore, true jika sudah login, false jika belum
    val statusLogin: StateFlow<Boolean?> = repositoryAuth.statusLogin
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
