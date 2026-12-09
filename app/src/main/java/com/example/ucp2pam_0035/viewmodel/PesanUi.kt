package com.example.ucp2pam_0035.viewmodel

import androidx.annotation.StringRes
import com.example.ucp2pam_0035.R
import com.example.ucp2pam_0035.modeldata.ResponseError
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

// Pesan untuk ditampilkan di UI, tanpa ViewModel perlu memegang Context.
// Resource berisi teks dari strings.xml yang dirender di View dengan stringResource.
// Teks berisi teks dinamis yang dikirim oleh backend.
sealed interface PesanUi {
    data class Teks(val nilai: String) : PesanUi
    class Resource(@StringRes val id: Int, vararg val args: Any) : PesanUi
}

// Pengurai JSON untuk membaca isi error dari backend
private val jsonError = Json { ignoreUnknownKeys = true }

// Mengubah exception dari Retrofit menjadi PesanUi
fun Throwable.toPesanUi(): PesanUi = when (this) {
    is HttpException -> {
        val error = response()?.errorBody()?.string()?.let {
            runCatching { jsonError.decodeFromString<ResponseError>(it) }.getOrNull()
        }
        val pesanValidasi = error?.errors.orEmpty().map { it.msg }.filter { it.isNotBlank() }
        val pesanServer = error?.message
        when {
            pesanValidasi.isNotEmpty() -> PesanUi.Teks(pesanValidasi.joinToString(System.lineSeparator()))
            !pesanServer.isNullOrBlank() -> PesanUi.Teks(pesanServer)
            else -> PesanUi.Resource(R.string.error_kode, code())
        }
    }
    is IOException -> PesanUi.Resource(R.string.error_koneksi)
    else -> PesanUi.Resource(R.string.error_umum)
}
