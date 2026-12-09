package com.example.ucp2pam_0035.uicontroller

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.uicontroller.route.DestinasiDetail
import com.example.ucp2pam_0035.uicontroller.route.DestinasiEdit
import com.example.ucp2pam_0035.uicontroller.route.DestinasiEntry
import com.example.ucp2pam_0035.uicontroller.route.DestinasiHome
import com.example.ucp2pam_0035.uicontroller.route.DestinasiLogin
import com.example.ucp2pam_0035.uicontroller.route.DestinasiRegister
import com.example.ucp2pam_0035.view.DetailHewanScreen
import com.example.ucp2pam_0035.view.EditHewanScreen
import com.example.ucp2pam_0035.view.EntryHewanScreen
import com.example.ucp2pam_0035.view.HomeScreen
import com.example.ucp2pam_0035.view.LoadingScreen
import com.example.ucp2pam_0035.view.LoginScreen
import com.example.ucp2pam_0035.view.RegisterScreen
import com.example.ucp2pam_0035.viewmodel.MainViewModel
import com.example.ucp2pam_0035.viewmodel.PenyediaViewModel

// Composable paling atas: memilih halaman awal (Login atau Home) sesuai status login
@Composable
fun TernakApp(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    viewModel: MainViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val statusLogin by viewModel.statusLogin.collectAsStateWithLifecycle()

    when (val sudahLogin = statusLogin) {
        null -> LoadingScreen(modifier) // masih membaca token dari DataStore
        else -> {
            val startDestination: Any = remember {
                if (sudahLogin) DestinasiHome else DestinasiLogin
            }

            // Jika token dihapus (logout atau token kedaluwarsa), kembali ke halaman login
            LaunchedEffect(sudahLogin) {
                val tujuanSekarang = navController.currentDestination
                if (!sudahLogin && tujuanSekarang != null &&
                    !tujuanSekarang.hasRoute<DestinasiLogin>() &&
                    !tujuanSekarang.hasRoute<DestinasiRegister>()
                ) {
                    navController.navigate(DestinasiLogin) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            HostNavigasi(
                navController = navController,
                startDestination = startDestination,
                modifier = modifier
            )
        }
    }
}

// Pesan hasil antar halaman dikirim lewat SavedStateHandle milik halaman tujuan,
// lalu ditampilkan sebagai Snackbar oleh halaman tersebut.
private fun NavHostController.kembaliDenganPesan(kunci: String, @StringRes pesan: Int) {
    previousBackStackEntry?.savedStateHandle?.set(kunci, pesan)
    navigateUp()
}

// Membaca pesan hasil yang dititipkan halaman lain sebagai State
@Composable
private fun NavBackStackEntry.pesanHasil(kunci: String): State<Int?> =
    savedStateHandle.getStateFlow<Int?>(kunci, null).collectAsStateWithLifecycle()

// Daftar semua halaman di NavHost beserta aksi perpindahannya
@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: Any,
    modifier: Modifier = Modifier
) {
    val kunciPesan = stringResource(R.string.key_pesan_hasil)

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable<DestinasiLogin> {
            LoginScreen(
                onLoginSukses = {
                    navController.navigate(DestinasiHome) {
                        popUpTo<DestinasiLogin> { inclusive = true }
                    }
                },
                navigateToRegister = { navController.navigate(DestinasiRegister) }
            )
        }
        composable<DestinasiRegister> {
            RegisterScreen(navigateBack = { navController.navigateUp() })
        }
        composable<DestinasiHome> { entry ->
            val pesanHasil by entry.pesanHasil(kunciPesan)
            HomeScreen(
                navigateToItemEntry = { navController.navigate(DestinasiEntry) },
                navigateToItemDetail = { navController.navigate(DestinasiDetail(it)) },
                pesanHasil = pesanHasil,
                onPesanHasilTampil = { entry.savedStateHandle[kunciPesan] = null }
            )
        }
        composable<DestinasiEntry> {
            EntryHewanScreen(
                navigateBack = { navController.navigateUp() },
                onSimpanSukses = {
                    navController.kembaliDenganPesan(kunciPesan, R.string.pesan_hewan_ditambahkan)
                }
            )
        }
        composable<DestinasiDetail> { entry ->
            val pesanHasil by entry.pesanHasil(kunciPesan)
            DetailHewanScreen(
                navigateToEditItem = { navController.navigate(DestinasiEdit(it)) },
                navigateBack = { navController.navigateUp() },
                onHapusSukses = {
                    // Pesan dititipkan ke Home karena halaman detail ikut ditutup
                    navController.getBackStackEntry<DestinasiHome>()
                        .savedStateHandle[kunciPesan] = R.string.pesan_hewan_dihapus
                    navController.popBackStack<DestinasiHome>(inclusive = false)
                },
                pesanHasil = pesanHasil,
                onPesanHasilTampil = { entry.savedStateHandle[kunciPesan] = null }
            )
        }
        composable<DestinasiEdit> {
            EditHewanScreen(
                navigateBack = { navController.navigateUp() },
                onSimpanSukses = {
                    navController.kembaliDenganPesan(kunciPesan, R.string.pesan_hewan_diperbarui)
                }
            )
        }
    }
}
