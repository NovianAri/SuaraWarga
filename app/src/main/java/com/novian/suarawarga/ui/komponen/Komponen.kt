package com.novian.suarawarga.ui.komponen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.ui.theme.StatusDilaporkan
import com.novian.suarawarga.ui.theme.StatusDiproses
import com.novian.suarawarga.ui.theme.StatusSelesai
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.IconButton

// =====================================================================
// HEADER LAYAR: judul besar rata kiri + subjudul + aksi opsional di kanan
// =====================================================================
@Composable
fun HeaderLayar(
    judul: String,
    subjudul: String? = null,
    modifier: Modifier = Modifier,
    aksi: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 24.dp, end = 12.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(judul, style = MaterialTheme.typography.headlineMedium)
            if (subjudul != null) {
                Text(
                    subjudul,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        aksi()
    }
}

// =====================================================================
// DAFTAR BERKELOMPOK: item-item menyatu dalam satu wadah krem,
// dipisah garis tipis. Hanya item pertama & terakhir yang sudutnya membulat.
// =====================================================================
@Composable
fun ItemGrup(
    indeks: Int,
    jumlah: Int,
    onKlik: (() -> Unit)? = null,
    isi: @Composable ColumnScope.() -> Unit
) {
    val r = 12.dp
    val bentuk = when {
        jumlah == 1 -> RoundedCornerShape(r)
        indeks == 0 -> RoundedCornerShape(topStart = r, topEnd = r)
        indeks == jumlah - 1 -> RoundedCornerShape(bottomStart = r, bottomEnd = r)
        else -> RectangleShape
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(bentuk)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .then(if (onKlik != null) Modifier.clickable(onClick = onKlik) else Modifier)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            content = isi
        )
        if (indeks < jumlah - 1) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 20.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}

// Wadah tunggal (untuk halaman detail / form)
@Composable
fun KartuSuara(
    modifier: Modifier = Modifier,
    onKlik: (() -> Unit)? = null,
    isi: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .then(if (onKlik != null) Modifier.clickable(onClick = onKlik) else Modifier)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = isi
    )
}

// =====================================================================
// META & LABEL: teks polos, bukan chip
// =====================================================================

// "Kegiatan · 20 Des": kategori berwarna terakota, sisanya abu hangat
@Composable
fun BarisMeta(kategori: String, keterangan: String? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            kategori,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.tertiary
        )
        if (keterangan != null) {
            Text(
                "  ·  $keterangan",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LabelKategori(kategori: String, modifier: Modifier = Modifier) {
    Text(
        kategori,
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.tertiary
    )
}

// "● Diproses": titik berwarna + teks
@Composable
fun LabelStatus(status: String, modifier: Modifier = Modifier) {
    val warna: Color = when (status) {
        "Diproses" -> StatusDiproses
        "Selesai" -> StatusSelesai
        else -> StatusDilaporkan
    }
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(warna))
        Text("  $status", style = MaterialTheme.typography.labelMedium, color = warna)
    }
}

// Ikon kecil + teks abu hangat
@Composable
fun InfoKecil(ikon: SymbolIcon, teks: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Ikon(ikon = ikon, ukuran = 16.dp, warna = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            teks,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// Avatar inisial kecil (pembuat pengumuman/aduan)
@Composable
fun AvatarInisial(nama: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Text(
            nama.take(1).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

// =====================================================================
// FILTER: pil espresso untuk yang aktif, teks polos untuk yang lain
// =====================================================================
// =====================================================================
// TAB FILTER: teks polos, yang aktif diberi garis bawah espresso
// =====================================================================
@Composable
fun TabFilter(teks: String, terpilih: Boolean, onKlik: () -> Unit) {
    Column(
        modifier = Modifier
            .clickable(onClick = onKlik)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = teks,
            style = MaterialTheme.typography.labelLarge,
            color = if (terpilih) MaterialTheme.colorScheme.onSurface
            else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .height(2.dp)
                .width(24.dp)
                .background(if (terpilih) MaterialTheme.colorScheme.primary else Color.Transparent)
        )
    }
}

// =====================================================================
// TOMBOL: kotak bersudut kecil (bukan pil)
// =====================================================================
@Composable
fun TombolUtama(
    teks: String,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    memuat: Boolean = false,
    ikon: SymbolIcon? = null
) {
    Button(
        onClick = onKlik,
        enabled = aktif && !memuat,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        if (memuat) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            if (ikon != null) {
                Ikon(ikon = ikon, ukuran = 18.dp)
                Spacer(Modifier.width(8.dp))
            }
            Text(teks, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun TombolGaris(
    teks: String,
    onKlik: () -> Unit,
    modifier: Modifier = Modifier,
    aktif: Boolean = true,
    ikon: SymbolIcon? = null
) {
    OutlinedButton(
        onClick = onKlik,
        enabled = aktif,
        shape = MaterialTheme.shapes.small,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
        modifier = modifier
    ) {
        if (ikon != null) {
            Ikon(ikon = ikon, ukuran = 18.dp)
            Spacer(Modifier.width(8.dp))
        }
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

// Tombol kecil di header, contoh: "+ Tulis"
@Composable
fun TombolHeader(teks: String, ikon: SymbolIcon, onKlik: () -> Unit) {
    Button(
        onClick = onKlik,
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Ikon(ikon = ikon, ukuran = 18.dp)
        Spacer(Modifier.width(6.dp))
        Text(teks, style = MaterialTheme.typography.labelLarge)
    }
}

// =====================================================================
// STATUS HALAMAN: memuat / kosong / error
// =====================================================================
@Composable
fun TampilanMemuat(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            strokeWidth = 2.dp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun TampilanKosong(
    ikon: SymbolIcon,
    judul: String,
    pesan: String,
    modifier: Modifier = Modifier,
    teksAksi: String? = null,
    onAksi: (() -> Unit)? = null
) {
    Column(
        modifier = modifier.fillMaxSize().padding(40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Ikon(ikon = ikon, ukuran = 40.dp, warna = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(16.dp))
        Text(judul, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(
            pesan,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (teksAksi != null && onAksi != null) {
            Spacer(Modifier.height(24.dp))
            TombolUtama(teks = teksAksi, onKlik = onAksi)
        }
    }
}

@Composable
fun TampilanError(pesan: String, onCobaLagi: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(40.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Ikon(ikon = MaterialSymbols.CLOUD_OFF, ukuran = 40.dp,
            warna = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text(
            pesan,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        TombolGaris(teks = "Coba lagi", onKlik = onCobaLagi)
    }
}

// =====================================================================
// TOMBOL IKON & BAR ATAS (untuk halaman Detail / Form)
// =====================================================================
@Composable
fun TombolIkon(
    ikon: SymbolIcon,
    deskripsi: String,               // wajib: dibacakan pembaca layar
    onKlik: () -> Unit,
    warna: Color = MaterialTheme.colorScheme.onSurface,
    aktif: Boolean = true
) {
    IconButton(onClick = onKlik, enabled = aktif) {
        Ikon(ikon = ikon, warna = warna, deskripsi = deskripsi)
    }
}

@Composable
fun BarAtas(
    judul: String,
    onKiri: () -> Unit,
    ikonKiri: SymbolIcon = MaterialSymbols.ARROW_BACK,
    deskripsiKiri: String = "Kembali",
    aksi: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TombolIkon(ikon = ikonKiri, deskripsi = deskripsiKiri, onKlik = onKiri)
        Text(
            text = judul,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 1,
            modifier = Modifier.weight(1f).padding(start = 4.dp)
        )
        aksi()
    }
}