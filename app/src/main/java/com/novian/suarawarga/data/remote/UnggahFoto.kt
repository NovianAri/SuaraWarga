package com.novian.suarawarga.data.remote

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import java.util.UUID

// Mengunggah foto ke Supabase Storage dan mengembalikan URL publiknya
suspend fun unggahFoto(namaBucket: String, data: ByteArray, ekstensi: String = "jpg"): String {
    val idPengguna = Supabase.client.auth.currentUserOrNull()?.id
        ?: error("Sesi berakhir, silakan login ulang")
    val bucket = Supabase.client.storage.from(namaBucket)
    // Policy Storage hanya mengizinkan upload ke folder bernama ID pengguna
    val namaFile = "$idPengguna/${UUID.randomUUID()}.$ekstensi"
    bucket.upload(namaFile, data) { upsert = false }
    return bucket.publicUrl(namaFile)
}