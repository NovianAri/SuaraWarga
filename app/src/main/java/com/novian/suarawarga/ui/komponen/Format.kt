package com.novian.suarawarga.ui.komponen

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Dipakai bersama oleh semua fitur.
// "2026-12-20" atau "2026-12-13T04:12:33+00:00" → "20 Des 2026"
fun formatTanggal(teks: String): String = try {
    LocalDate.parse(teks.take(10))
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
} catch (e: Exception) {
    teks
}