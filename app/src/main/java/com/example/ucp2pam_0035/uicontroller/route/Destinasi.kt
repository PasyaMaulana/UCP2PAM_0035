package com.example.ucp2pam_0035.uicontroller.route

import kotlinx.serialization.Serializable

// Rute navigasi type safe (Navigation Compose 2.8 ke atas).
// Tidak memakai string route, argumen dikirim sebagai properti class.

@Serializable
object DestinasiLogin

@Serializable
object DestinasiRegister

@Serializable
object DestinasiHome

@Serializable
object DestinasiEntry

@Serializable
data class DestinasiDetail(val idHewan: Int)

@Serializable
data class DestinasiEdit(val idHewan: Int)
