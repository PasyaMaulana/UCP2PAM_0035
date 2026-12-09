package com.example.ucp2pam_0035.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.repositori.RepositoryHewan
import com.example.ucp2pam_0035.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Status tampilan halaman detail
sealed interface StatusUiDetail {
    data class Success(val hewan: Hewan) : StatusUiDetail
    data class Error(val pesan: PesanUi) : StatusUiDetail
    object Loading : StatusUiDetail
}

// Mengatur data dan aksi di halaman detail hewan
class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan
) : ViewModel() {
    private val idHewan: Int = savedStateHandle.toRoute<DestinasiDetail>().idHewan

    var statusUiDetail: StatusUiDetail by mutableStateOf(StatusUiDetail.Loading)
        private set

    var isMenghapus by mutableStateOf(false)
        private set

    var pesanErrorHapus by mutableStateOf<PesanUi?>(null)
        private set

    fun loadHewan() {
        viewModelScope.launch {
            if (statusUiDetail !is StatusUiDetail.Success) statusUiDetail = StatusUiDetail.Loading
            statusUiDetail = try {
                repositoryHewan.getSatuHewan(idHewan)
                    ?.let { StatusUiDetail.Success(it) }
                    ?: StatusUiDetail.Error(PesanUi.Resource(R.string.error_hewan_tidak_ditemukan))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                StatusUiDetail.Error(e.toPesanUi())
            }
        }
    }

    fun hapusHewan(onSukses: () -> Unit) {
        if (isMenghapus) return
        viewModelScope.launch {
            isMenghapus = true
            pesanErrorHapus = null
            try {
                repositoryHewan.hapusHewan(idHewan)
                onSukses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesanErrorHapus = e.toPesanUi()
            } finally {
                isMenghapus = false
            }
        }
    }
}
