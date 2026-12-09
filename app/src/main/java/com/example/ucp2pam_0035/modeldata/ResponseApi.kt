package com.example.ucp2pam_0035.modeldata

import kotlinx.serialization.Serializable

// Format balasan sukses endpoint hewan, berisi success, message, dan data
@Serializable
data class ResponseApi<T>(
    val success: Boolean = false,
    val message: String = "",
    val data: T? = null
)

// Balasan yang hanya berisi pesan, misalnya setelah menghapus hewan
@Serializable
data class ResponsePesan(
    val success: Boolean = false,
    val message: String = ""
)

// Format balasan error, berisi message atau daftar errors dari validasi backend
@Serializable
data class ResponseError(
    val message: String? = null,
    val errors: List<ErrorValidasi>? = null
)

@Serializable
data class ErrorValidasi(
    val msg: String = ""
)
