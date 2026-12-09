package com.example.ucp2pam_0035.view

import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormatSymbols
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.StatusHewan
import com.example.ucp2pam_0035.viewmodel.PesanUi
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// Merender PesanUi dari ViewModel menjadi teks
@Composable
fun PesanUi.asString(): String = when (this) {
    is PesanUi.Teks -> nilai
    is PesanUi.Resource -> stringResource(id, *args)
}

// Layar penuh dengan indikator loading di tengah
@Composable
fun LoadingScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

// Tampilan kosong / informasi: ikon, pesan, dan aksi opsional
@Composable
fun TampilanInfo(
    ikon: ImageVector,
    pesan: String,
    modifier: Modifier = Modifier,
    aksi: @Composable () -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(dimensionResource(R.dimen.padding_section)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_large), Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = ikon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(dimensionResource(R.dimen.ukuran_ikon_besar))
        )
        Text(
            text = pesan,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        aksi()
    }
}

// Layar error berisi pesan dan tombol coba lagi
@Composable
fun ErrorScreen(pesan: PesanUi, retryAction: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        TampilanInfo(ikon = Icons.Default.Warning, pesan = pesan.asString()) {
            OutlinedButton(onClick = retryAction) { Text(stringResource(R.string.btn_coba_lagi)) }
        }
    }
}

// Tombol utama selebar layar dengan indikator loading
@Composable
fun TombolUtama(
    teks: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.tinggi_tombol))
    ) {
        if (isLoading) IndikatorLoadingTombol() else Text(teks)
    }
}

// Indikator loading kecil untuk ditaruh di dalam tombol
@Composable
fun IndikatorLoadingTombol(warna: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    CircularProgressIndicator(
        modifier = Modifier.size(dimensionResource(R.dimen.ukuran_progress_tombol)),
        strokeWidth = dimensionResource(R.dimen.tebal_progress_tombol),
        color = warna
    )
}

// Lingkaran berisi huruf pertama nama hewan
@Composable
fun AvatarInisial(
    nama: String,
    ukuran: Dp,
    modifier: Modifier = Modifier,
    gayaTeks: TextStyle = MaterialTheme.typography.titleMedium
) {
    Box(
        modifier = modifier
            .size(ukuran)
            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nama.trim().firstOrNull()?.uppercaseChar()?.toString().orEmpty(),
            style = gayaTeks,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// Warna khas tiap status: hijau = tersedia, merah = terjual
@Composable
fun StatusHewan.warnaLatar(): Color = colorResource(
    when (this) {
        StatusHewan.TERSEDIA -> R.color.status_tersedia_latar
        StatusHewan.TERJUAL -> R.color.status_terjual_latar
    }
)

// Warna teks untuk setiap status hewan
@Composable
fun StatusHewan.warnaTeks(): Color = colorResource(
    when (this) {
        StatusHewan.TERSEDIA -> R.color.status_tersedia_teks
        StatusHewan.TERJUAL -> R.color.status_terjual_teks
    }
)

// Label status hewan berbentuk kapsul dengan warna sesuai status
@Composable
fun ChipStatus(status: StatusHewan, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = status.warnaLatar(),
        contentColor = status.warnaTeks()
    ) {
        Text(
            text = stringResource(status.label),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(
                horizontal = dimensionResource(R.dimen.padding_small),
                vertical = dimensionResource(R.dimen.padding_extra_small)
            )
        )
    }
}

// Menampilkan Snackbar untuk pesan hasil yang dikirim halaman sebelumnya
// (mis. "Hewan berhasil ditambahkan"). Pesan langsung ditandai sudah tampil
// agar tidak muncul lagi saat halaman dibuka ulang.
@Composable
fun EfekPesanHasil(
    @StringRes pesan: Int?,
    snackbarHostState: SnackbarHostState,
    onPesanTampil: () -> Unit
) {
    val resources = LocalResources.current
    val scope = rememberCoroutineScope()
    val onPesanTampilTerbaru by rememberUpdatedState(onPesanTampil)
    LaunchedEffect(pesan) {
        if (pesan == null) return@LaunchedEffect
        val teks = resources.getString(pesan)
        onPesanTampilTerbaru()
        // Diluncurkan di scope terpisah agar tidak batal saat pesan di-reset ke null
        scope.launch { snackbarHostState.showSnackbar(teks) }
    }
}

// Bagian fungsi format data

// Menampilkan angka dengan pemisah ribuan saat diketik, contoh 25000000 tampil sebagai 25.000.000.
// Nilai aslinya tetap angka polos, jadi yang dikirim ke backend tidak berubah.
class PemisahRibuanTransformation(private val pemisah: Char) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val angka = text.text
        val hasil = StringBuilder()
        val keTampilan = IntArray(angka.length + 1)
        val keAsli = mutableListOf<Int>()
        angka.forEachIndexed { i, karakter ->
            if (i > 0 && (angka.length - i) % 3 == 0) {
                hasil.append(pemisah)
                keAsli.add(i)
            }
            keTampilan[i] = hasil.length
            hasil.append(karakter)
            keAsli.add(i)
        }
        keTampilan[angka.length] = hasil.length
        keAsli.add(angka.length)

        val pemetaan = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                keTampilan[offset.coerceIn(0, angka.length)]

            override fun transformedToOriginal(offset: Int): Int =
                keAsli[offset.coerceIn(0, keAsli.lastIndex)]
        }
        return TransformedText(AnnotatedString(hasil.toString()), pemetaan)
    }

    override fun equals(other: Any?) = other is PemisahRibuanTransformation && other.pemisah == pemisah
    override fun hashCode() = pemisah.hashCode()
}

// Pemisah ribuan sesuai locale aplikasi (Indonesia = titik)
@Composable
fun rememberPemisahRibuan(): PemisahRibuanTransformation {
    val localeTag = stringResource(R.string.locale_id)
    return remember(localeTag) {
        PemisahRibuanTransformation(
            DecimalFormatSymbols.getInstance(Locale.forLanguageTag(localeTag)).groupingSeparator
        )
    }
}

// Membuat pemformat tanggal dengan pola, locale, dan zona waktu tertentu
fun buatFormatTanggal(pola: String, locale: Locale, zonaWaktu: String): SimpleDateFormat =
    SimpleDateFormat(pola, locale).apply {
        timeZone = TimeZone.getTimeZone(zonaWaktu)
        isLenient = false
    }

// Mengubah angka menjadi format rupiah, contoh 25000000 menjadi Rp25.000.000
@Composable
fun formatRupiah(nilai: Long): String {
    val localeTag = stringResource(R.string.locale_id)
    val digitDesimal = integerResource(R.integer.digit_desimal_rupiah)
    return remember(nilai, localeTag, digitDesimal) {
        NumberFormat.getCurrencyInstance(Locale.forLanguageTag(localeTag))
            .apply { maximumFractionDigits = digitDesimal }
            .format(nilai)
    }
}

// Mengubah tanggal dari backend ke format tampilan, contoh 2024-05-10 menjadi 10 Mei 2024
@Composable
fun formatTanggalTampil(tanggalApi: String): String {
    val polaApi = stringResource(R.string.format_tanggal_api)
    val polaTampil = stringResource(R.string.format_tanggal_tampil)
    val localeTag = stringResource(R.string.locale_id)
    val zonaWaktu = stringResource(R.string.zona_waktu_utc)
    return remember(tanggalApi, polaApi, polaTampil, localeTag, zonaWaktu) {
        runCatching {
            val tanggal = buatFormatTanggal(polaApi, Locale.ROOT, zonaWaktu).parse(tanggalApi)
            if (tanggal == null) tanggalApi
            else buatFormatTanggal(polaTampil, Locale.forLanguageTag(localeTag), zonaWaktu).format(tanggal)
        }.getOrDefault(tanggalApi)
    }
}
