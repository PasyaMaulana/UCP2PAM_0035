package com.example.ucp2pam_0035.view

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.ucp2pam_0035.R

// Top bar aplikasi dengan tombol kembali dan aksi opsional.
// Jika isJudulBrand bernilai true, judul tampil biru tebal rata kiri seperti di halaman login.
// Jika false, judul tampil biasa di tengah untuk halaman yang punya tombol kembali.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TernakTopAppBar(
    title: String,
    canNavigateBack: Boolean,
    modifier: Modifier = Modifier,
    isJudulBrand: Boolean = false,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigateUp: () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    val warna = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
        scrolledContainerColor = MaterialTheme.colorScheme.background
    )
    val navigationIcon: @Composable () -> Unit = {
        if (canNavigateBack) {
            IconButton(onClick = navigateUp) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.cd_kembali)
                )
            }
        }
    }

    if (isJudulBrand) {
        TopAppBar(
            title = {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            },
            modifier = modifier,
            scrollBehavior = scrollBehavior,
            colors = warna,
            navigationIcon = navigationIcon,
            actions = actions
        )
    } else {
        CenterAlignedTopAppBar(
            title = { Text(title, fontWeight = FontWeight.SemiBold) },
            modifier = modifier,
            scrollBehavior = scrollBehavior,
            colors = warna,
            navigationIcon = navigationIcon,
            actions = actions
        )
    }
}
