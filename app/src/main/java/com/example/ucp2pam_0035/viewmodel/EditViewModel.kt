package com.example.ucp2pam_0035.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.repositori.RepositoryHewan
import com.example.ucp2pam_0035.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Mengatur form edit hewan
class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryHewan: RepositoryHewan,
    private val aturan: AturanHewan
) : ViewModel() {
    private val idHewan: Int = savedStateHandle.toRoute<DestinasiEdit>().idHewan

    var uiStateHewan by mutableStateOf(UiStateHewan())
        private set

    var isMemuat by mutableStateOf(true)
        private set

    var pesanErrorMuat by mutableStateOf<PesanUi?>(null)
        private set

    init {
        loadHewan()
    }

    fun loadHewan() {
        viewModelScope.launch {
            isMemuat = true
            pesanErrorMuat = null
            try {
                val hewan = repositoryHewan.getSatuHewan(idHewan)
                if (hewan != null) {
                    uiStateHewan = hewan.toUiStateHewan()
                } else {
                    pesanErrorMuat = PesanUi.Resource(R.string.error_hewan_tidak_ditemukan)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                pesanErrorMuat = e.toPesanUi()
            } finally {
                isMemuat = false
            }
        }
    }

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = uiStateHewan.perbaruiInput(detailHewan, aturan)
    }

    fun updateHewan(onSukses: () -> Unit) {
        if (uiStateHewan.isLoading) return
        uiStateHewan = uiStateHewan.tandaiSubmit(aturan)
        if (uiStateHewan.errorHewan.adaError) return

        viewModelScope.launch {
            uiStateHewan = uiStateHewan.copy(isLoading = true, pesanError = null)
            try {
                repositoryHewan.editHewan(idHewan, uiStateHewan.detailHewan.toRequestHewan())
                uiStateHewan = uiStateHewan.copy(isLoading = false)
                onSukses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiStateHewan = uiStateHewan.copy(isLoading = false, pesanError = e.toPesanUi())
            }
        }
    }
}
