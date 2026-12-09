package com.example.ucp2pam_0035.viewmodel

import com.example.ucp2pam_0035.R

// Batas validasi, dibaca dari res/values/integers.xml oleh PenyediaViewModel.
// hargaMaksimal adalah batas kolom INTEGER di database, agar tidak gagal di server.
data class AturanHewan(val hargaMaksimal: Long)

// Pesan error per kolom; null = kolom valid
data class ErrorHewan(
    val nama: PesanUi? = null,
    val jenis: PesanUi? = null,
    val harga: PesanUi? = null
) {
    val adaError: Boolean get() = nama != null || jenis != null || harga != null
}

// Setelah submit pertama, error ikut diperbarui setiap kali input berubah
fun UiStateHewan.perbaruiInput(detailHewan: DetailHewan, aturan: AturanHewan): UiStateHewan = copy(
    detailHewan = detailHewan,
    errorHewan = if (sudahSubmit) detailHewan.validasi(aturan) else ErrorHewan(),
    pesanError = null
)

// Dipanggil saat tombol Simpan ditekan: tandai sudah submit lalu validasi semua kolom
fun UiStateHewan.tandaiSubmit(aturan: AturanHewan): UiStateHewan = copy(
    sudahSubmit = true,
    errorHewan = detailHewan.validasi(aturan),
    pesanError = null
)

// Aturan disamakan dengan backend (src/validations/hewan.validation.js):
// nama & jenis wajib diisi, harga berupa angka dan lebih dari 0.
fun DetailHewan.validasi(aturan: AturanHewan): ErrorHewan = ErrorHewan(
    nama = validasiWajib(nama, R.string.error_nama_wajib),
    jenis = validasiWajib(jenis, R.string.error_jenis_wajib),
    harga = validasiHarga(harga, aturan.hargaMaksimal)
)

// Kolom wajib diisi, tidak boleh kosong atau hanya spasi
private fun validasiWajib(nilai: String, errorWajib: Int): PesanUi? =
    if (nilai.isBlank()) PesanUi.Resource(errorWajib) else null

// Wajib diisi, lebih dari 0, dan muat di kolom INTEGER database
private fun validasiHarga(nilai: String, hargaMaksimal: Long): PesanUi? {
    if (nilai.isBlank()) return PesanUi.Resource(R.string.error_harga_wajib)
    val harga = nilai.toLongOrNull()
    return when {
        harga == null || harga > hargaMaksimal -> PesanUi.Resource(R.string.error_harga_maks)
        harga <= 0 -> PesanUi.Resource(R.string.error_harga_min)
        else -> null
    }
}
