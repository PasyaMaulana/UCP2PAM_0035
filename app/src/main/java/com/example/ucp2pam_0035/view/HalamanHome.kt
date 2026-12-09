package com.example.ucp2pam_0035.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.modeldata.StatusHewan
import com.example.ucp2pam_0035.viewmodel.HomeViewModel
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0035.viewmodel.StatusUiHewan

// Kerangka dashboard: top bar, tombol tambah, snackbar, tarik untuk refresh, dan dialog logout
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes pesanHasil: Int? = null,
    onPesanHasilTampil: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val username by viewModel.username.collectAsStateWithLifecycle()
    var tampilDialogLogout by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Pesan dari halaman tambah/hapus, mis. "Hewan berhasil ditambahkan"
    EfekPesanHasil(pesanHasil, snackbarHostState, onPesanHasilTampil)

    // Muat ulang setiap kali halaman ini tampil (termasuk setelah tambah/edit/hapus)
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.loadHewan() }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.judul_home),
                canNavigateBack = false,
                isJudulBrand = true,
                actions = {
                    IconButton(onClick = { tampilDialogLogout = true }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = stringResource(R.string.cd_keluar)
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = navigateToItemEntry,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_tambah_hewan))
            }
        }
    ) { innerPadding ->
        // Tarik layar ke bawah untuk memuat ulang daftar hewan
        PullToRefreshBox(
            isRefreshing = viewModel.isMemuatUlang,
            onRefresh = viewModel::muatUlang,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            HomeBody(
                username = username.orEmpty(),
                statusUiHewan = viewModel.listHewan,
                onHewanClick = navigateToItemDetail,
                retryAction = viewModel::loadHewan,
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    if (tampilDialogLogout) {
        AlertDialog(
            onDismissRequest = { tampilDialogLogout = false },
            title = { Text(stringResource(R.string.dialog_logout_judul)) },
            text = { Text(stringResource(R.string.dialog_logout_pesan)) },
            confirmButton = {
                TextButton(onClick = {
                    tampilDialogLogout = false
                    viewModel.logout()
                }) { Text(stringResource(R.string.btn_keluar)) }
            },
            dismissButton = {
                TextButton(onClick = { tampilDialogLogout = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

// Isi dashboard sesuai status: loading, error, atau daftar hewan
@Composable
fun HomeBody(
    username: String,
    statusUiHewan: StatusUiHewan,
    onHewanClick: (Int) -> Unit,
    retryAction: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (statusUiHewan) {
        is StatusUiHewan.Loading -> LoadingScreen(modifier)
        is StatusUiHewan.Error -> ErrorScreen(statusUiHewan.pesan, retryAction, modifier)
        is StatusUiHewan.Success -> {
            val paddingLayar = dimensionResource(R.dimen.padding_large)
            LazyColumn(
                modifier = modifier,
                contentPadding = PaddingValues(
                    start = paddingLayar,
                    end = paddingLayar,
                    bottom = dimensionResource(R.dimen.padding_bawah_list)
                ),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                item {
                    KartuSapaan(
                        username = username,
                        total = statusUiHewan.hewan.size,
                        tersedia = statusUiHewan.jumlahTersedia,
                        terjual = statusUiHewan.jumlahTerjual,
                        modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small))
                    )
                }
                item {
                    Text(
                        text = stringResource(R.string.judul_daftar_hewan),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(
                            top = dimensionResource(R.dimen.padding_large),
                            bottom = dimensionResource(R.dimen.padding_extra_small)
                        )
                    )
                }
                if (statusUiHewan.hewan.isEmpty()) {
                    item {
                        TampilanInfo(
                            ikon = Icons.AutoMirrored.Filled.List,
                            pesan = stringResource(R.string.list_kosong)
                        )
                    }
                } else {
                    items(items = statusUiHewan.hewan, key = { it.id }) { hewan ->
                        ItemHewan(hewan = hewan, onClick = { onHewanClick(hewan.id) })
                    }
                }
            }
        }
    }
}

// Kartu biru berisi sapaan dan ringkasan jumlah hewan
@Composable
private fun KartuSapaan(
    username: String,
    total: Int,
    tersedia: Int,
    terjual: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        shape = MaterialTheme.shapes.large,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(R.dimen.padding_large)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.sapaan, username),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.sapaan_subjudul),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                AvatarInisial(
                    nama = username,
                    ukuran = dimensionResource(R.dimen.ukuran_avatar_profil),
                    gayaTeks = MaterialTheme.typography.titleLarge
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
                KotakStatistik(
                    angka = total,
                    label = stringResource(R.string.label_total_hewan),
                    warnaAngka = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                KotakStatistik(
                    angka = tersedia,
                    label = stringResource(R.string.status_tersedia),
                    warnaAngka = StatusHewan.TERSEDIA.warnaTeks(),
                    modifier = Modifier.weight(1f)
                )
                KotakStatistik(
                    angka = terjual,
                    label = stringResource(R.string.status_terjual),
                    warnaAngka = StatusHewan.TERJUAL.warnaTeks(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

// Kotak kecil berisi satu angka ringkasan dan labelnya
@Composable
private fun KotakStatistik(
    angka: Int,
    label: String,
    warnaAngka: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_medium),
                vertical = dimensionResource(R.dimen.padding_medium)
            )
        ) {
            Text(
                text = angka.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = warnaAngka
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// Kartu satu hewan di daftar: nama, jenis, harga, dan status
@Composable
fun ItemHewan(hewan: Hewan, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedCard(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_large),
                vertical = dimensionResource(R.dimen.padding_medium)
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_medium))
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.format_jenis_harga, hewan.jenis, formatRupiah(hewan.harga)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ChipStatus(hewan.status)
        }
    }
}
