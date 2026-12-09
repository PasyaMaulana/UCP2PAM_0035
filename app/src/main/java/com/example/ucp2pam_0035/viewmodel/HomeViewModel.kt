package com.example.ucp2pam_0035.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.modeldata.StatusHewan
import com.example.ucp2pam_0035.repositori.RepositoryAuth
import com.example.ucp2pam_0035.repositori.RepositoryHewan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Status tampilan daftar hewan
sealed interface StatusUiHewan {
    data class Success(val hewan: List<Hewan> = listOf()) : StatusUiHewan {
        val jumlahTersedia: Int get() = hewan.count { it.status == StatusHewan.TERSEDIA }
        val jumlahTerjual: Int get() = hewan.count { it.status == StatusHewan.TERJUAL }
    }
    data class Error(val pesan: PesanUi) : StatusUiHewan
    object Loading : StatusUiHewan
}

// Mengatur data di halaman dashboard
class HomeViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val repositoryAuth: RepositoryAuth
) : ViewModel() {
    var listHewan: StatusUiHewan by mutableStateOf(StatusUiHewan.Loading)
        private set

    // true saat pengguna menarik layar ke bawah (pull-to-refresh)
    var isMemuatUlang by mutableStateOf(false)
        private set

    val username: StateFlow<String?> = repositoryAuth.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Dipanggil setiap halaman Home tampil (ON_RESUME), jadi data selalu terbaru.
    // Data lama tetap ditampilkan selama data baru dimuat.
    fun loadHewan() {
        viewModelScope.launch { ambilHewan() }
    }

    // Pull-to-refresh: sama seperti loadHewan, tapi menampilkan indikator tarik
    fun muatUlang() {
        if (isMemuatUlang) return
        viewModelScope.launch {
            isMemuatUlang = true
            try {
                ambilHewan()
            } finally {
                isMemuatUlang = false
            }
        }
    }

    private suspend fun ambilHewan() {
        if (listHewan !is StatusUiHewan.Success) listHewan = StatusUiHewan.Loading
        listHewan = try {
            StatusUiHewan.Success(repositoryHewan.getHewan())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            StatusUiHewan.Error(e.toPesanUi())
        }
    }

    fun logout() {
        viewModelScope.launch { repositoryAuth.logout() }
    }
}
