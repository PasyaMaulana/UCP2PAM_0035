package com.example.ucp2pam_0035.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0035.viewmodel.RegisterViewModel

// Form register dengan validasi per kolom, setelah berhasil kembali ke halaman login
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val context = LocalContext.current
    val uiState = viewModel.uiState
    val input = uiState.input
    val pesanSukses = stringResource(R.string.toast_register_sukses)

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_register),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(dimensionResource(R.dimen.padding_extra_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
        ) {
            Text(
                text = stringResource(R.string.register_subjudul),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = dimensionResource(R.dimen.padding_small))
            )

            val errorUsername = uiState.errorUsername?.asString()
            OutlinedTextField(
                value = input.username,
                onValueChange = { viewModel.updateInput(input.copy(username = it)) },
                label = { Text(stringResource(R.string.label_username)) },
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = errorUsername != null,
                supportingText = errorUsername?.let { { Text(it) } },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )

            val errorEmail = uiState.errorEmail?.asString()
            OutlinedTextField(
                value = input.email,
                onValueChange = { viewModel.updateInput(input.copy(email = it)) },
                label = { Text(stringResource(R.string.label_email)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                enabled = !uiState.isLoading,
                isError = errorEmail != null,
                supportingText = errorEmail?.let { { Text(it) } },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            )

            FieldPassword(
                value = input.password,
                onValueChange = { viewModel.updateInput(input.copy(password = it)) },
                label = stringResource(R.string.label_password_min, viewModel.minPassword),
                enabled = !uiState.isLoading,
                errorText = uiState.errorPassword?.asString()
            )
            FieldPassword(
                value = input.konfirmasiPassword,
                onValueChange = { viewModel.updateInput(input.copy(konfirmasiPassword = it)) },
                label = stringResource(R.string.label_konfirmasi_password),
                enabled = !uiState.isLoading,
                errorText = uiState.errorKonfirmasi?.asString()
            )

            uiState.pesanError?.let {
                Text(
                    text = it.asString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            TombolUtama(
                teks = stringResource(R.string.btn_daftar),
                onClick = {
                    viewModel.register {
                        Toast.makeText(context, pesanSukses, Toast.LENGTH_SHORT).show()
                        navigateBack()
                    }
                },
                enabled = uiState.isValid,
                isLoading = uiState.isLoading,
                modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small))
            )
        }
    }
}
