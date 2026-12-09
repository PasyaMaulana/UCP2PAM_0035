package com.example.ucp2pam_0035.modeldata

import androidx.annotation.StringRes
import com.example.ucp2pam_0035.R
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Nilai status sesuai ENUM di backend; label tampilannya diambil dari strings.xml
@Serializable
enum class StatusHewan(@StringRes val label: Int) {
    @SerialName("tersedia")
    TERSEDIA(R.string.status_tersedia),

    @SerialName("terjual")
    TERJUAL(R.string.status_terjual)
}

@Serializable
data class Hewan(
    val id: Int,
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String? = null,
    val harga: Long,
    val status: StatusHewan = StatusHewan.TERSEDIA
)

@Serializable
data class RequestHewan(
    val nama: String,
    val jenis: String,
    @SerialName("tanggal_lahir")
    val tanggalLahir: String?,
    val harga: Long,
    val status: StatusHewan
)
