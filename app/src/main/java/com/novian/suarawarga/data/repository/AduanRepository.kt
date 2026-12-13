package com.novian.suarawarga.data.repository

import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.AduanBaru
import com.novian.suarawarga.data.remote.Supabase
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.auth.auth

// Satu-satunya tempat yang berbicara langsung dengan tabel aduan
class AduanRepository {

    // Read. Kalau kategori null berarti semua aduan, terbaru di atas
    suspend fun ambilDaftarAduan(kategori: String? = null): List<Aduan> =
        Supabase.client.from("aduan").select {
            filter { if (kategori != null) eq("kategori", kategori) }
            order("dibuat_pada", Order.DESCENDING)
        }.decodeList<Aduan>()

    suspend fun ambilAduan(id: Long): Aduan =
        Supabase.client.from("aduan").select {
            filter { eq("id", id) }
        }.decodeSingle<Aduan>()

    // Create
    suspend fun tambahAduan(aduan: AduanBaru) {
        Supabase.client.from("aduan").insert(aduan)
    }

    fun idPenggunaSaya(): String? = Supabase.client.auth.currentUserOrNull()?.id

    // Update. Dengan RLS, hanya aduan milik sendiri yang benar-benar berubah
    suspend fun ubahAduan(
        id: Long,
        judul: String,
        deskripsi: String,
        kategori: String,
        lokasi: String,
        status: String
    ) {
        Supabase.client.from("aduan").update({
            set("judul", judul)
            set("deskripsi", deskripsi)
            set("kategori", kategori)
            set("lokasi", lokasi)
            set("status", status)
        }) {
            filter { eq("id", id) }
        }
    }

    // Delete. Dengan RLS, hanya aduan milik sendiri yang benar-benar terhapus
    suspend fun hapusAduan(id: Long) {
        Supabase.client.from("aduan").delete {
            filter { eq("id", id) }
        }
    }

    // Read khusus aduan milik sendiri
    suspend fun ambilAduanSaya(penggunaId: String): List<Aduan> =
        Supabase.client.from("aduan").select {
            filter { eq("pengguna_id", penggunaId) }
            order("dibuat_pada", Order.DESCENDING)
        }.decodeList<Aduan>()
}