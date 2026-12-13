package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.ui.theme.SuaraWargaTheme

@Composable
fun AduanItem(
    aduan: Aduan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = onClick, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto dimuat dari URL Supabase Storage oleh Coil
            AsyncImage(
                model = aduan.fotoUrl,
                contentDescription = aduan.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = aduan.judul,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${aduan.kategori} | ${aduan.lokasi}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = aduan.status,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = warnaStatus(aduan.status)
                )
            }
        }
    }
}

private fun warnaStatus(status: String): Color = when (status) {
    "Diproses" -> Color(0xFF1565C0)
    "Selesai" -> Color(0xFF2E7D32)
    else -> Color(0xFFB26A00)
}

@Preview(showBackground = true)
@Composable
private fun AduanItemPreview() {
    SuaraWargaTheme {
        AduanItem(
            aduan = Aduan(
                id = 1,
                judul = "Jalan berlubang di depan SD",
                deskripsi = "Lubang cukup dalam dan membahayakan pengendara",
                kategori = "Infrastruktur",
                lokasi = "RT 03 RW 02",
                status = "Dilaporkan"
            ),
            onClick = {}
        )
    }
}