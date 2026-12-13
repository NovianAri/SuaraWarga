package com.novian.suarawarga.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profil(
    val id: String,
    @SerialName("nama_lengkap") val namaLengkap: String,
    @SerialName("foto_url") val fotoUrl: String? = null,
    @SerialName("dibuat_pada") val dibuatPada: String
)