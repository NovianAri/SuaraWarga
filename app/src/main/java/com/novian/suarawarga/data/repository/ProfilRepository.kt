package com.novian.suarawarga.data.repository

import com.novian.suarawarga.data.model.Profil
import com.novian.suarawarga.data.remote.Supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.storage.storage

class ProfilRepository {

    private val client = Supabase.client

    fun emailSaatIni(): String? = client.auth.currentUserOrNull()?.email

    private fun idSaya(): String =
        client.auth.currentUserOrNull()?.id ?: error("Sesi berakhir, silakan login ulang")

    // R: profil milik pengguna yang sedang login
    suspend fun ambilProfilSaya(): Profil =
        client.from("profil").select {
            filter { eq("id", idSaya()) }
        }.decodeSingle()

    // U: ubah nama lengkap
    suspend fun ubahNama(namaBaru: String) {
        client.from("profil").update({
            set("nama_lengkap", namaBaru)
        }) {
            filter { eq("id", idSaya()) }
        }
    }

    // Upload foto ke Cloud Storage (bucket foto-profil),
    // lalu simpan URL publiknya ke kolom foto_url di tabel profil
    suspend fun unggahFotoProfil(bytes: ByteArray): String {
        val id = idSaya()
        // Nama file unik agar gambar lama tidak tertahan di cache
        val path = "$id/profil_${System.currentTimeMillis()}.jpg"

        val bucket = client.storage.from("foto-profil")
        bucket.upload(path, bytes) { upsert = true }
        val urlPublik = bucket.publicUrl(path)

        client.from("profil").update({
            set("foto_url", urlPublik)
        }) {
            filter { eq("id", id) }
        }
        return urlPublik
    }
}