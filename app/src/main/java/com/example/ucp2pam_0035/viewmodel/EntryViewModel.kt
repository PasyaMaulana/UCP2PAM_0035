package com.example.ucp2pam_0035.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0035.modeldata.Hewan
import com.example.ucp2pam_0035.modeldata.RequestHewan
import com.example.ucp2pam_0035.modeldata.StatusHewan
import com.example.ucp2pam_0035.repositori.RepositoryHewan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Mengatur form tambah hewan
class EntryViewModel(
    private val repositoryHewan: RepositoryHewan,
    private val aturan: AturanHewan
) : ViewModel() {
    var uiStateHewan by mutableStateOf(UiStateHewan())
        private set

    fun updateUiState(detailHewan: DetailHewan) {
        uiStateHewan = uiStateHewan.perbaruiInput(detailHewan, aturan)
    }

    fun simpanHewan(onSukses: () -> Unit) {
        if (uiStateHewan.isLoading) return
        uiStateHewan = uiStateHewan.tandaiSubmit(aturan)
        if (uiStateHewan.errorHewan.adaError) return

        viewModelScope.launch {
            uiStateHewan = uiStateHewan.copy(isLoading = true, pesanError = null)
            try {
                repositoryHewan.postHewan(uiStateHewan.detailHewan.toRequestHewan())
                uiStateHewan = uiStateHewan.copy(isLoading = false)
                onSukses()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiStateHewan = uiStateHewan.copy(isLoading = false, pesanError = e.toPesanUi())
            }
        }
    }
}

// State lengkap form hewan: isi kolom, error, dan status loading
data class UiStateHewan(
    val detailHewan: DetailHewan = DetailHewan(),
    val errorHewan: ErrorHewan = ErrorHewan(),
    // Error baru ditampilkan setelah tombol Simpan ditekan sekali
    val sudahSubmit: Boolean = false,
    val isLoading: Boolean = false,
    val pesanError: PesanUi? = null
)

// State form; harga & tanggal disimpan sebagai String agar mudah diketik
data class DetailHewan(
    val id: Int = 0,
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: StatusHewan = StatusHewan.TERSEDIA
)

// Mengubah isi form menjadi data yang dikirim ke backend
fun DetailHewan.toRequestHewan(): RequestHewan = RequestHewan(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toLong(),
    status = status
)

// Mengubah data hewan dari backend menjadi isi form
fun Hewan.toDetailHewan(): DetailHewan = DetailHewan(
    id = id,
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir.orEmpty(),
    harga = harga.toString(),
    status = status
)

// Membuat state form awal dari data hewan, dipakai halaman edit
fun Hewan.toUiStateHewan(): UiStateHewan = UiStateHewan(detailHewan = toDetailHewan())
