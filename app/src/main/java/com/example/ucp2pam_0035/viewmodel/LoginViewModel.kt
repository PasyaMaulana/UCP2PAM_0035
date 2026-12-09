package com.example.ucp2pam_0035.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0035.repositori.RepositoryAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// State form login: email, password, loading, dan pesan error
data class UiStateLogin(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val pesanError: PesanUi? = null
) {
    val isValid: Boolean get() = email.isNotBlank() && password.isNotBlank()
}

// Mengatur input dan proses login
class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {
    var uiState by mutableStateOf(UiStateLogin())
        private set

    fun updateEmail(email: String) {
        uiState = uiState.copy(email = email, pesanError = null)
    }

    fun updatePassword(password: String) {
        uiState = uiState.copy(password = password, pesanError = null)
    }

    fun login(onSukses: () -> Unit) {
        if (!uiState.isValid || uiState.isLoading) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                repositoryAuth.login(uiState.email.trim(), uiState.password)
                uiState = uiState.copy(isLoading = false)
                onSukses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(isLoading = false, pesanError = e.toPesanUi())
            }
        }
    }
}
