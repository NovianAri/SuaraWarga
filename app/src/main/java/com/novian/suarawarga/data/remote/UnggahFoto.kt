package com.novian.suarawarga.data.remote

import io.github.jan.supabase.storage.storage
import java.util.UUID

// Mengunggah foto ke Supabase Storage dan mengembalikan URL publiknya
suspend fun unggahFoto(namaBucket: String, data: ByteArray, ekstensi: String = "jpg"): String {
    val bucket = Supabase.client.storage.from(namaBucket)
    val namaFile = "${UUID.randomUUID()}.$ekstensi"
    bucket.upload(namaFile, data) { upsert = false }
    return bucket.publicUrl(namaFile)
}