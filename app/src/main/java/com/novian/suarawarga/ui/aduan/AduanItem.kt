package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.ui.komponen.BarisMeta
import com.novian.suarawarga.ui.komponen.InfoKecil
import com.novian.suarawarga.ui.komponen.ItemGrup
import com.novian.suarawarga.ui.komponen.LabelStatus
import com.novian.suarawarga.ui.komponen.formatTanggal
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import dev.vicart.compose.material.symbols.MaterialSymbols

// ItemView: satu baris aduan di dalam kelompok daftar.
// indeks & jumlah menentukan sudut membulat (atas/bawah) dan garis pemisah.
@Composable
fun AduanItem(
    aduan: Aduan,
    onClick: () -> Unit,
    indeks: Int = 0,
    jumlah: Int = 1
) {
    ItemGrup(indeks = indeks, jumlah = jumlah, onKlik = onClick) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                BarisMeta(
                    kategori = aduan.kategori,
                    keterangan = aduan.dibuatPada.takeIf { it.isNotBlank() }?.let { formatTanggal(it) }
                )
                Text(
                    text = aduan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                InfoKecil(ikon = MaterialSymbols.LOCATION_ON, teks = aduan.lokasi)
                LabelStatus(aduan.status, modifier = Modifier.padding(top = 2.dp))
            }

            // Foto dimuat dari URL Supabase Storage oleh Coil
            if (aduan.fotoUrl != null) {
                AsyncImage(
                    model = aduan.fotoUrl,
                    contentDescription = aduan.judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(76.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F1)
@Composable
private fun AduanItemPreview() {
    SuaraWargaTheme {
        Column(Modifier.padding(20.dp)) {
            AduanItem(
                aduan = Aduan(
                    id = 1, judul = "Jalan berlubang di depan SD",
                    kategori = "Infrastruktur", lokasi = "RT 03 RW 02",
                    status = "Dilaporkan", dibuatPada = "2026-12-13"
                ),
                onClick = {}, indeks = 0, jumlah = 2
            )
            AduanItem(
                aduan = Aduan(
                    id = 2, judul = "Sampah menumpuk di pasar",
                    kategori = "Kebersihan", lokasi = "Pasar Induk",
                    status = "Diproses", dibuatPada = "2026-12-12"
                ),
                onClick = {}, indeks = 1, jumlah = 2
            )
        }
    }
}