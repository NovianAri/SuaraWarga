package com.novian.suarawarga.ui.komponen

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.vicart.compose.material.symbols.MaterialSymbol
import dev.vicart.compose.material.symbols.SymbolIcon

// Satu pintu untuk semua ikon di aplikasi (gaya Rounded).
// Contoh pemakaian: Ikon(MaterialSymbols.PERSON)
@Composable
fun Ikon(
    ikon: SymbolIcon,
    modifier: Modifier = Modifier,
    terisi: Boolean = false,          // true = versi solid (misalnya tab yang sedang aktif)
    ukuran: Dp = 24.dp,
    warna: Color = LocalContentColor.current,
    deskripsi: String? = null         // dibacakan oleh pembaca layar (aksesibilitas)
) {
    val modifierAkhir = if (deskripsi != null) {
        modifier.semantics { contentDescription = deskripsi }
    } else modifier

    if (terisi) {
        MaterialSymbol.Filled.Rounded(icon = ikon, size = ukuran, tint = warna, modifier = modifierAkhir)
    } else {
        MaterialSymbol.Outlined.Rounded(icon = ikon, size = ukuran, tint = warna, modifier = modifierAkhir)
    }
}