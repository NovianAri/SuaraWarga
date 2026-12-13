package com.novian.suarawarga.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Satu baris tabel aduan (hasil SELECT)
@Serializable
data class Aduan(
    val id: Long = 0,
    @SerialName("pengguna_id") val penggunaId: String = "",
    val judul: String = "",
    val deskripsi: String = "",
    val kategori: String = "",
    val lokasi: String = "",
    @SerialName("foto_url") val fotoUrl: String? = null,
    val status: String = "Dilaporkan",
    @SerialName("dibuat_pada") val dibuatPada: String = ""
)

// Data yang dikirim saat INSERT. Kolom id, pengguna_id, status, dan dibuat_pada
// tidak dikirim karena diisi otomatis oleh database
@Serializable
data class AduanBaru(
    val judul: String,
    val deskripsi: String,
    val kategori: String,
    val lokasi: String,
    @SerialName("foto_url") val fotoUrl: String? = null
)

// Kategori ini harus sama persis dengan constraint di tabel
val daftarKategori = listOf("Infrastruktur", "Kebersihan", "Keamanan", "Pelayanan", "Lainnya")
// Pilihan status yang tampil di layar Edit
val daftarStatus = listOf("Dilaporkan", "Diproses", "Selesai")