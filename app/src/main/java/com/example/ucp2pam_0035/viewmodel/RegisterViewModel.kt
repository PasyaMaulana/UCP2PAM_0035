package com.example.ucp2pam_0035.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.RequestRegister
import com.example.ucp2pam_0035.repositori.RepositoryAuth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Isi kolom form register
data class InputRegister(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val konfirmasiPassword: String = ""
)

// State form register: isi kolom, error per kolom, dan status loading
data class UiStateRegister(
    val input: InputRegister = InputRegister(),
    val errorUsername: PesanUi? = null,
    val errorEmail: PesanUi? = null,
    val errorPassword: PesanUi? = null,
    val errorKonfirmasi: PesanUi? = null,
    val isValid: Boolean = false,
    val isLoading: Boolean = false,
    val pesanError: PesanUi? = null
)

// minUsername dan minPassword diambil dari res/values/integers.xml
// (dikirim lewat PenyediaViewModel), disamakan dengan validasi backend.
class RegisterViewModel(
    private val repositoryAuth: RepositoryAuth,
    val minUsername: Int,
    val minPassword: Int
) : ViewModel() {
    var uiState by mutableStateOf(UiStateRegister())
        private set

    fun updateInput(input: InputRegister) {
        val username = input.username.trim()

        val errorUsername = when {
            input.username.isEmpty() -> null
            username.length < minUsername -> PesanUi.Resource(R.string.error_username_min, minUsername)
            username.any { it.isWhitespace() } -> PesanUi.Resource(R.string.error_username_spasi)
            else -> null
        }
        val errorEmail =
            if (input.email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(input.email.trim()).matches())
                PesanUi.Resource(R.string.error_email_format) else null
        val errorPassword =
            if (input.password.isNotEmpty() && input.password.length < minPassword)
                PesanUi.Resource(R.string.error_password_min, minPassword) else null
        val errorKonfirmasi =
            if (input.konfirmasiPassword.isNotEmpty() && input.konfirmasiPassword != input.password)
                PesanUi.Resource(R.string.error_konfirmasi_password) else null

        val semuaTerisi = username.isNotEmpty() && input.email.isNotBlank() &&
                input.password.isNotEmpty() && input.konfirmasiPassword.isNotEmpty()

        uiState = uiState.copy(
            input = input,
            errorUsername = errorUsername,
            errorEmail = errorEmail,
            errorPassword = errorPassword,
            errorKonfirmasi = errorKonfirmasi,
            isValid = semuaTerisi && listOf(errorUsername, errorEmail, errorPassword, errorKonfirmasi).all { it == null },
            pesanError = null
        )
    }

    fun register(onSukses: () -> Unit) {
        if (!uiState.isValid || uiState.isLoading) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, pesanError = null)
            try {
                repositoryAuth.register(
                    RequestRegister(
                        username = uiState.input.username.trim(),
                        email = uiState.input.email.trim(),
                        password = uiState.input.password
                    )
                )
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
