package com.example.ucp2pam_0035.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.viewmodel.DetailViewModel
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0035.viewmodel.PesanUi
import com.example.ucp2pam_0035.viewmodel.StatusUiDetail

// Kerangka halaman detail: top bar, snackbar, dan isi sesuai status loading, error, atau data
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailHewanScreen(
    navigateToEditItem: (Int) -> Unit,
    navigateBack: () -> Unit,
    onHapusSukses: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes pesanHasil: Int? = null,
    onPesanHasilTampil: () -> Unit = {},
    viewModel: DetailViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    // Muat ulang saat tampil, termasuk setelah kembali dari halaman edit
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.loadHewan() }
    val status = viewModel.statusUiDetail
    val snackbarHostState = remember { SnackbarHostState() }

    // Pesan dari halaman edit: "Perubahan berhasil disimpan"
    EfekPesanHasil(pesanHasil, snackbarHostState, onPesanHasilTampil)

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_detail),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        val bodyModifier = Modifier.padding(innerPadding)
        when (status) {
            is StatusUiDetail.Loading -> LoadingScreen(bodyModifier)
            is StatusUiDetail.Error -> ErrorScreen(status.pesan, viewModel::loadHewan, bodyModifier)
            is StatusUiDetail.Success -> DetailHewanBody(
                hewan = status.hewan,
                isMenghapus = viewModel.isMenghapus,
                pesanErrorHapus = viewModel.pesanErrorHapus,
                onEdit = { navigateToEditItem(status.hewan.id) },
                onHapus = { viewModel.hapusHewan(onSukses = onHapusSukses) },
                modifier = bodyModifier
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.padding_extra_large))
            )
        }
    }
}

// Isi halaman detail: nama, status, rincian, tombol aksi, dan dialog konfirmasi hapus
@Composable
private fun DetailHewanBody(
    hewan: Hewan,
    isMenghapus: Boolean,
    pesanErrorHapus: PesanUi?,
    onEdit: () -> Unit,
    onHapus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var tampilKonfirmasi by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_large))
    ) {
        // Judul: nama & status
        Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            Text(
                text = hewan.nama,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold
            )
            ChipStatus(hewan.status)
        }

        // Rincian (urutan sama dengan form: jenis, harga, tanggal lahir)
        Column {
            HorizontalDivider()
            BarisDetail(stringResource(R.string.label_jenis), hewan.jenis)
            HorizontalDivider()
            BarisDetail(stringResource(R.string.label_harga), formatRupiah(hewan.harga))
            HorizontalDivider()
            BarisDetail(
                stringResource(R.string.label_tanggal_lahir),
                hewan.tanggalLahir?.let { formatTanggalTampil(it) } ?: stringResource(R.string.nilai_kosong)
            )
            HorizontalDivider()
        }

        pesanErrorHapus?.let {
            Text(
                text = it.asString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Aksi
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))) {
            val tinggiTombol = dimensionResource(R.dimen.tinggi_tombol)
            Button(
                onClick = onEdit,
                enabled = !isMenghapus,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .weight(1f)
                    .height(tinggiTombol)
            ) {
                IsiTombol(ikon = Icons.Default.Edit, teks = stringResource(R.string.btn_edit))
            }
            OutlinedButton(
                onClick = { tampilKonfirmasi = true },
                enabled = !isMenghapus,
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .weight(1f)
                    .height(tinggiTombol)
            ) {
                if (isMenghapus) IndikatorLoadingTombol(warna = MaterialTheme.colorScheme.error)
                else IsiTombol(ikon = Icons.Default.Delete, teks = stringResource(R.string.btn_hapus))
            }
        }
    }

    if (tampilKonfirmasi) {
        AlertDialog(
            onDismissRequest = { tampilKonfirmasi = false },
            title = { Text(stringResource(R.string.dialog_hapus_judul)) },
            text = { Text(stringResource(R.string.dialog_hapus_pesan, hewan.nama)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        tampilKonfirmasi = false
                        onHapus()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.btn_hapus)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilKonfirmasi = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

// Ikon kecil + teks di dalam tombol
@Composable
private fun IsiTombol(ikon: ImageVector, teks: String) {
    Icon(ikon, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
    Text(teks)
}

// Satu baris rincian dengan label di kiri dan nilai di kanan
@Composable
private fun BarisDetail(label: String, nilai: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_large)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = nilai,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}
