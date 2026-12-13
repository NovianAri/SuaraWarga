package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.novian.suarawarga.data.model.daftarStatus
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.BarisMeta
import com.novian.suarawarga.ui.komponen.InfoKecil
import com.novian.suarawarga.ui.komponen.KartuSuara
import com.novian.suarawarga.ui.komponen.LabelStatus
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolIkon
import com.novian.suarawarga.ui.komponen.formatTanggal
import com.novian.suarawarga.ui.theme.StatusDilaporkan
import com.novian.suarawarga.ui.theme.StatusDiproses
import com.novian.suarawarga.ui.theme.StatusSelesai
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun DetailAduanScreen(
    id: Long,                       // id aduan, dikirim dari layar daftar lewat navigasi
    viewModel: AduanViewModel,
    onKembali: () -> Unit,
    onEdit: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    var tampilkanDialogHapus by rememberSaveable { mutableStateOf(false) }

    // Minta ViewModel mengambil data aduan ini saat layar dibuka
    LaunchedEffect(id) { viewModel.ambilDetailAduan(id) }

    val aduan = uiState.aduanTerpilih

    Scaffold(
        topBar = {
            BarAtas(judul = "Aduan", onKiri = onKembali) {
                // Edit & Hapus hanya untuk pemilik aduan
                if (aduan != null && aduan.penggunaId == uiState.idPengguna) {
                    TombolIkon(
                        ikon = MaterialSymbols.EDIT,
                        deskripsi = "Edit aduan",
                        onKlik = { onEdit(aduan.id) }
                    )
                    TombolIkon(
                        ikon = MaterialSymbols.DELETE,
                        deskripsi = "Hapus aduan",
                        warna = MaterialTheme.colorScheme.error,
                        onKlik = { tampilkanDialogHapus = true }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            uiState.sedangMemuatDetail -> TampilanMemuat(modifier)

            aduan == null -> TampilanError(
                pesan = uiState.pesanError ?: "Aduan tidak ditemukan",
                onCobaLagi = { viewModel.ambilDetailAduan(id) },
                modifier = modifier
            )

            else -> Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Foto diambil dari URL Supabase Storage oleh Coil
                if (aduan.fotoUrl != null) {
                    AsyncImage(
                        model = aduan.fotoUrl,
                        contentDescription = aduan.judul,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.large)
                    )
                }

                BarisMeta(
                    kategori = aduan.kategori,
                    keterangan = aduan.dibuatPada.takeIf { it.isNotBlank() }?.let { "Dilaporkan ${formatTanggal(it)}" }
                )
                Text(text = aduan.judul, style = MaterialTheme.typography.headlineSmall)

                // Status + progres tindak lanjut
                KartuSuara {
                    LabelStatus(aduan.status)
                    ProgresStatus(aduan.status)
                }

                KartuSuara {
                    InfoKecil(ikon = MaterialSymbols.LOCATION_ON, teks = "Lokasi")
                    Text(aduan.lokasi, style = MaterialTheme.typography.bodyLarge)
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(aduan.deskripsi, style = MaterialTheme.typography.bodyLarge)

                uiState.pesanError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    // Aksi berisiko: konfirmasi tetap memakai TEKS, bukan ikon
    if (tampilkanDialogHapus && aduan != null) {
        AlertDialog(
            onDismissRequest = { tampilkanDialogHapus = false },
            title = { Text("Hapus aduan?") },
            text = { Text("Aduan ini akan dihapus permanen.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanDialogHapus = false
                    viewModel.hapusAduan(aduan.id, onSelesai = onKembali)
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanDialogHapus = false }) { Text("Batal") }
            }
        )
    }
}

// Tiga segmen: Dilaporkan → Diproses → Selesai.
// Segmen terisi sampai tahap status saat ini.
@Composable
private fun ProgresStatus(status: String) {
    val tahapSekarang = daftarStatus.indexOf(status).coerceAtLeast(0)
    val warna = when (status) {
        "Diproses" -> StatusDiproses
        "Selesai" -> StatusSelesai
        else -> StatusDilaporkan
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            daftarStatus.forEachIndexed { indeks, _ ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(
                            if (indeks <= tahapSekarang) warna
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
        Row {
            daftarStatus.forEach { nama ->
                Text(
                    nama,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}