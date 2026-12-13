package com.novian.suarawarga.ui.pengumuman

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.ui.komponen.formatTanggal
import java.time.LocalDate
import java.time.ZoneOffset

// Implicit Intent: kita tidak menyebut aplikasi tujuan secara langsung.
// Android yang menawarkan aplikasi yang bisa menangani aksi tersebut.

// Mengirim isi pengumuman sebagai teks (WhatsApp, Telegram, Gmail, dll.)
fun bagikanPengumuman(context: Context, pengumuman: Pengumuman) {
    val teks = buildString {
        appendLine("[${pengumuman.kategori}] ${pengumuman.judul}")
        pengumuman.tanggalKegiatan?.let { appendLine("Tanggal kegiatan: ${formatTanggal(it)}") }
        appendLine()
        appendLine(pengumuman.isi)
        appendLine()
        append("Dibagikan dari aplikasi SuaraWarga")
    }
    val kirim = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, pengumuman.judul)
        putExtra(Intent.EXTRA_TEXT, teks)
    }
    context.startActivity(Intent.createChooser(kirim, "Bagikan pengumuman"))
}

// Membuka aplikasi kalender dengan acara seharian yang sudah terisi.
// Mengembalikan false jika tidak ada tanggal atau tidak ada aplikasi kalender.
fun simpanKeKalender(context: Context, pengumuman: Pengumuman): Boolean {
    val tanggal = pengumuman.tanggalKegiatan
        ?.let { runCatching { LocalDate.parse(it.take(10)) }.getOrNull() }
        ?: return false

    // Acara seharian (all-day) dihitung dari tengah malam UTC
    val mulai = tanggal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val selesai = tanggal.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

    val intent = Intent(Intent.ACTION_INSERT).apply {
        data = CalendarContract.Events.CONTENT_URI
        putExtra(CalendarContract.Events.TITLE, pengumuman.judul)
        putExtra(CalendarContract.Events.DESCRIPTION, pengumuman.isi)
        putExtra(CalendarContract.EXTRA_EVENT_ALL_DAY, true)
        putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, mulai)
        putExtra(CalendarContract.EXTRA_EVENT_END_TIME, selesai)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}