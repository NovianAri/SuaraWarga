package com.novian.suarawarga.ui.komponen

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.time.temporal.ChronoUnit

// Dipakai bersama oleh semua fitur.
// "2026-12-20" atau "2026-12-13T04:12:33+00:00" → "20 Des 2026"
fun formatTanggal(teks: String): String = try {
    LocalDate.parse(teks.take(10))
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
} catch (e: Exception) {
    teks
}

// "2026-12-20" → "Hari ini" / "Besok" / "7 hari lagi".
// null jika tanggal sudah lewat atau formatnya tidak dikenali.
fun labelHitungMundur(teks: String, hariIni: LocalDate = LocalDate.now()): String? = try {
    val selisih = ChronoUnit.DAYS.between(hariIni, LocalDate.parse(teks.take(10)))
    when {
        selisih < 0L -> null
        selisih == 0L -> "Hari ini"
        selisih == 1L -> "Besok"
        else -> "$selisih hari lagi"
    }
} catch (e: Exception) {
    null
}