package com.example.ucp2pam_0035.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.StatusHewan
import com.example.ucp2pam_0035.viewmodel.DetailHewan
import com.example.ucp2pam_0035.viewmodel.EntryViewModel
import com.example.ucp2pam_0035.viewmodel.ErrorHewan
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0035.viewmodel.UiStateHewan
import java.util.Locale

// Kerangka halaman tambah hewan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryHewanScreen(
    navigateBack: () -> Unit,
    onSimpanSukses: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_entry),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { innerPadding ->
        EntryHewanBody(
            uiStateHewan = viewModel.uiStateHewan,
            onHewanValueChange = viewModel::updateUiState,
            onSaveClick = { viewModel.simpanHewan(onSukses = onSimpanSukses) },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .fillMaxWidth()
        )
    }
}

// Isi halaman form: kolom input, pesan error, dan tombol simpan
@Composable
fun EntryHewanBody(
    uiStateHewan: UiStateHewan,
    onHewanValueChange: (DetailHewan) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.padding_extra_large)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_large))
    ) {
        FormHewan(
            detailHewan = uiStateHewan.detailHewan,
            errorHewan = uiStateHewan.errorHewan,
            onValueChange = onHewanValueChange,
            enabled = !uiStateHewan.isLoading,
            modifier = Modifier.fillMaxWidth()
        )
        uiStateHewan.pesanError?.let {
            Text(
                text = it.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
        TombolUtama(
            teks = stringResource(R.string.btn_simpan),
            onClick = onSaveClick,
            isLoading = uiStateHewan.isLoading
        )
    }
}

// Kumpulan kolom input data hewan: nama, jenis, harga, tanggal lahir, dan status
@Composable
fun FormHewan(
    detailHewan: DetailHewan,
    modifier: Modifier = Modifier,
    errorHewan: ErrorHewan = ErrorHewan(),
    onValueChange: (DetailHewan) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
    ) {
        val errorNama = errorHewan.nama?.asString()
        val errorJenis = errorHewan.jenis?.asString()
        val errorHarga = errorHewan.harga?.asString()

        OutlinedTextField(
            value = detailHewan.nama,
            onValueChange = { onValueChange(detailHewan.copy(nama = it)) },
            label = { Text(stringResource(R.string.label_nama_hewan)) },
            isError = errorNama != null,
            supportingText = errorNama?.let { { Text(it) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailHewan.jenis,
            onValueChange = { onValueChange(detailHewan.copy(jenis = it)) },
            label = { Text(stringResource(R.string.label_jenis_hewan)) },
            isError = errorJenis != null,
            supportingText = errorJenis?.let { { Text(it) } },
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        OutlinedTextField(
            value = detailHewan.harga,
            onValueChange = { input ->
                if (input.all { it.isDigit() }) onValueChange(detailHewan.copy(harga = input))
            },
            label = { Text(stringResource(R.string.label_harga_hewan)) },
            prefix = { Text(stringResource(R.string.prefix_rupiah)) },
            visualTransformation = rememberPemisahRibuan(),
            isError = errorHarga != null,
            supportingText = errorHarga?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        FieldTanggal(
            value = detailHewan.tanggalLahir,
            onValueChange = { onValueChange(detailHewan.copy(tanggalLahir = it)) },
            enabled = enabled
        )

        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Text(
                text = stringResource(R.string.label_status),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                StatusHewan.entries.forEach { status ->
                    val terpilih = detailHewan.status == status
                    FilterChip(
                        selected = terpilih,
                        onClick = { onValueChange(detailHewan.copy(status = status)) },
                        enabled = enabled,
                        label = { Text(stringResource(status.label)) },
                        leadingIcon = if (terpilih) {
                            { Icon(Icons.Default.Check, contentDescription = null) }
                        } else null
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.keterangan_wajib),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Kolom tanggal lahir yang membuka kalender saat ditekan
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FieldTanggal(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var tampilPicker by remember { mutableStateOf(false) }
    val polaApi = stringResource(R.string.format_tanggal_api)
    val zonaWaktu = stringResource(R.string.zona_waktu_utc)
    val formatApi = remember(polaApi, zonaWaktu) { buatFormatTanggal(polaApi, Locale.ROOT, zonaWaktu) }

    OutlinedTextField(
        value = if (value.isBlank()) value else formatTanggalTampil(value),
        onValueChange = {},
        readOnly = true,
        label = { Text(stringResource(R.string.label_tanggal_lahir_opsional)) },
        trailingIcon = {
            Row {
                if (value.isNotBlank()) {
                    IconButton(onClick = { onValueChange("") }, enabled = enabled) {
                        Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.cd_hapus_tanggal))
                    }
                }
                IconButton(onClick = { tampilPicker = true }, enabled = enabled) {
                    Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.cd_pilih_tanggal))
                }
            }
        },
        enabled = enabled,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    )

    if (tampilPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = runCatching { formatApi.parse(value)?.time }.getOrNull(),
            selectableDates = object : SelectableDates {
                // Tanggal lahir tidak boleh di masa depan
                override fun isSelectableDate(utcTimeMillis: Long) =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { tampilPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { onValueChange(formatApi.format(it)) }
                    tampilPicker = false
                }) { Text(stringResource(R.string.btn_pilih)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilPicker = false }) { Text(stringResource(R.string.btn_batal)) }
            }
        ) {
            DatePicker(state = state)
        }
    }
}
