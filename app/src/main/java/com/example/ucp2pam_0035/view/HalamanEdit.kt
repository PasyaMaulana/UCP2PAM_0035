package com.example.ucp2pam_0035.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.viewmodel.EditViewModel
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel

// Memuat data hewan lalu menampilkan form edit, atau loading dan error bila perlu
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    navigateBack: () -> Unit,
    onSimpanSukses: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_edit),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        val bodyModifier = Modifier.padding(innerPadding)
        val pesanErrorMuat = viewModel.pesanErrorMuat
        when {
            viewModel.isMemuat -> LoadingScreen(bodyModifier)
            pesanErrorMuat != null -> ErrorScreen(pesanErrorMuat, viewModel::loadHewan, bodyModifier)
            else -> EntryHewanBody(
                uiStateHewan = viewModel.uiStateHewan,
                onHewanValueChange = viewModel::updateUiState,
                onSaveClick = { viewModel.updateHewan(onSukses = onSimpanSukses) },
                modifier = bodyModifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            )
        }
    }
}
