package com.example.ucp2pam_0035.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RequestRegister(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class RequestLogin(
    val email: String,
    val password: String
)

@Serializable
data class Akun(
    val id: String = "",
    val username: String = "",
    val email: String = ""
)

@Serializable
data class ResponseRegister(
    val message: String = "",
    val data: Akun? = null
)

@Serializable
data class ResponseLogin(
    val message: String = "",
    val token: String = "",
    val user: Akun? = null
)
