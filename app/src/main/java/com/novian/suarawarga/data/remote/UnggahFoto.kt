package com.novian.suarawarga.data.remote

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.UUID

// Mengunggah foto ke Supabase Storage dan mengembalikan URL publiknya.
// Dipakai oleh fitur Aduan (bucket foto-aduan) dan Profil (bucket foto-profil).
suspend fun unggahFoto(namaBucket: String, data: ByteArray): String {
    val idPengguna = Supabase.client.auth.currentUserOrNull()?.id
        ?: error("Sesi berakhir, silakan login ulang")
    val bucket = Supabase.client.storage.from(namaBucket)
    // Policy Storage hanya mengizinkan upload ke folder bernama ID pengguna
    val namaFile = "$idPengguna/${UUID.randomUUID()}.jpg"
    bucket.upload(namaFile, data) { upsert = false }
    return bucket.publicUrl(namaFile)
}

// Membaca foto dari galeri lalu mengubahnya menjadi JPEG maks. 1080px (kualitas 80%),
// agar upload cepat dan hemat kuota. Dijalankan di thread IO.
suspend fun kompresFoto(contentResolver: ContentResolver, uri: Uri): ByteArray =
    withContext(Dispatchers.IO) {
        val asli = contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
            ?: error("Foto tidak dapat dibaca")
        val skala = minOf(1f, 1080f / maxOf(asli.width, asli.height))
        val kecil = if (skala < 1f) {
            Bitmap.createScaledBitmap(
                asli, (asli.width * skala).toInt(), (asli.height * skala).toInt(), true
            )
        } else asli
        ByteArrayOutputStream().use { output ->
            kecil.compress(Bitmap.CompressFormat.JPEG, 80, output)
            output.toByteArray()
        }
    }