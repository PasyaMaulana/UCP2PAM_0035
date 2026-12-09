package com.example.ucp2pam_0035.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import com.example.ucp2pam_0035.R

// Skema warna biru untuk mode terang, warnanya diambil dari colors.xml
@Composable
private fun skemaBiruTerang(): ColorScheme = lightColorScheme(
    primary = colorResource(R.color.biru_primary),
    onPrimary = colorResource(R.color.biru_on_primary),
    primaryContainer = colorResource(R.color.biru_primary_container),
    onPrimaryContainer = colorResource(R.color.biru_on_primary_container),
    secondary = colorResource(R.color.biru_secondary),
    onSecondary = colorResource(R.color.biru_on_secondary),
    secondaryContainer = colorResource(R.color.biru_secondary_container),
    onSecondaryContainer = colorResource(R.color.biru_on_secondary_container),
    tertiary = colorResource(R.color.biru_tertiary),
    onTertiary = colorResource(R.color.biru_on_tertiary),
    tertiaryContainer = colorResource(R.color.biru_tertiary_container),
    onTertiaryContainer = colorResource(R.color.biru_on_tertiary_container),
    error = colorResource(R.color.biru_error),
    onError = colorResource(R.color.biru_on_error),
    errorContainer = colorResource(R.color.biru_error_container),
    onErrorContainer = colorResource(R.color.biru_on_error_container),
    background = colorResource(R.color.biru_background),
    onBackground = colorResource(R.color.biru_on_background),
    surface = colorResource(R.color.biru_surface),
    onSurface = colorResource(R.color.biru_on_surface),
    surfaceVariant = colorResource(R.color.biru_surface_variant),
    onSurfaceVariant = colorResource(R.color.biru_on_surface_variant),
    outline = colorResource(R.color.biru_outline),
    outlineVariant = colorResource(R.color.biru_outline_variant),
    surfaceContainerLowest = colorResource(R.color.biru_surface_container_lowest),
    surfaceContainerLow = colorResource(R.color.biru_surface_container_low),
    surfaceContainer = colorResource(R.color.biru_surface_container),
    surfaceContainerHigh = colorResource(R.color.biru_surface_container_high),
    surfaceContainerHighest = colorResource(R.color.biru_surface_container_highest)
)

// Skema warna biru untuk mode gelap, warnanya diambil dari colors.xml
@Composable
private fun skemaBiruGelap(): ColorScheme = darkColorScheme(
    primary = colorResource(R.color.biru_gelap_primary),
    onPrimary = colorResource(R.color.biru_gelap_on_primary),
    primaryContainer = colorResource(R.color.biru_gelap_primary_container),
    onPrimaryContainer = colorResource(R.color.biru_gelap_on_primary_container),
    secondary = colorResource(R.color.biru_gelap_secondary),
    onSecondary = colorResource(R.color.biru_gelap_on_secondary),
    secondaryContainer = colorResource(R.color.biru_gelap_secondary_container),
    onSecondaryContainer = colorResource(R.color.biru_gelap_on_secondary_container),
    tertiary = colorResource(R.color.biru_gelap_tertiary),
    onTertiary = colorResource(R.color.biru_gelap_on_tertiary),
    tertiaryContainer = colorResource(R.color.biru_gelap_tertiary_container),
    onTertiaryContainer = colorResource(R.color.biru_gelap_on_tertiary_container),
    error = colorResource(R.color.biru_gelap_error),
    onError = colorResource(R.color.biru_gelap_on_error),
    errorContainer = colorResource(R.color.biru_gelap_error_container),
    onErrorContainer = colorResource(R.color.biru_gelap_on_error_container),
    background = colorResource(R.color.biru_gelap_background),
    onBackground = colorResource(R.color.biru_gelap_on_background),
    surface = colorResource(R.color.biru_gelap_surface),
    onSurface = colorResource(R.color.biru_gelap_on_surface),
    surfaceVariant = colorResource(R.color.biru_gelap_surface_variant),
    onSurfaceVariant = colorResource(R.color.biru_gelap_on_surface_variant),
    outline = colorResource(R.color.biru_gelap_outline),
    outlineVariant = colorResource(R.color.biru_gelap_outline_variant),
    surfaceContainerLowest = colorResource(R.color.biru_gelap_surface_container_lowest),
    surfaceContainerLow = colorResource(R.color.biru_gelap_surface_container_low),
    surfaceContainer = colorResource(R.color.biru_gelap_surface_container),
    surfaceContainerHigh = colorResource(R.color.biru_gelap_surface_container_high),
    surfaceContainerHighest = colorResource(R.color.biru_gelap_surface_container_highest)
)

// Tema biru TernakKU. Dynamic color sengaja tidak dipakai agar warna selalu biru.
@Composable
fun UCP2PAM_0035Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val shapes = Shapes(
        small = RoundedCornerShape(dimensionResource(R.dimen.radius_kecil)),
        medium = RoundedCornerShape(dimensionResource(R.dimen.radius_sedang)),
        large = RoundedCornerShape(dimensionResource(R.dimen.radius_besar))
    )

    MaterialTheme(
        colorScheme = if (darkTheme) skemaBiruGelap() else skemaBiruTerang(),
        typography = Typography,
        shapes = shapes,
        content = content
    )
}
