package com.novian.suarawarga.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Bentuk data saat DIBACA dari tabel pengumuman
@Serializable
data class Pengumuman(
    val id: Long,
    @SerialName("pengguna_id") val penggunaId: String,
    val judul: String,
    val isi: String,
    val kategori: String,
    @SerialName("tanggal_kegiatan") val tanggalKegiatan: String? = null, // format "2026-12-20"
    @SerialName("dibuat_pada") val dibuatPada: String,
    val profil: ProfilRingkas? = null // hasil join: nama pembuat pengumuman
)

// Bentuk data saat MENGIRIM (tambah/ubah). Tanpa id & pengguna_id,
// karena keduanya diisi otomatis oleh Supabase.
@Serializable
data class PengumumanInput(
    val judul: String,
    val isi: String,
    val kategori: String,
    @SerialName("tanggal_kegiatan") val tanggalKegiatan: String? = null
)

// Dipakai juga oleh fitur Aduan (Shevia) untuk menampilkan nama pembuat
@Serializable
data class ProfilRingkas(
    @SerialName("nama_lengkap") val namaLengkap: String
)