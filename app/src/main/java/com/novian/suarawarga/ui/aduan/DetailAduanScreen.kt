package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import androidx.compose.material3.OutlinedButton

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

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.sedangMemuatDetail ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                aduan == null ->
                    Column(
                        modifier = Modifier.align(Alignment.Center).padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.pesanError ?: "Aduan tidak ditemukan",
                            color = MaterialTheme.colorScheme.error
                        )
                        Button(onClick = { viewModel.ambilDetailAduan(id) }) { Text("Coba lagi") }
                        TextButton(onClick = onKembali) { Text("Kembali") }
                    }

                else ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(onClick = onKembali) { Text("Kembali") }

                        // Foto diambil dari URL Supabase Storage oleh Coil
                        if (aduan.fotoUrl != null) {
                            AsyncImage(
                                model = aduan.fotoUrl,
                                contentDescription = aduan.judul,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Text("Tidak ada foto", style = MaterialTheme.typography.bodySmall)
                        }

                        Text(
                            text = aduan.judul,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Status: ${aduan.status}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("Kategori: ${aduan.kategori}")
                        Text("Lokasi: ${aduan.lokasi}")
                        Text("Dilaporkan: ${aduan.dibuatPada.take(10)}")
                        Text(aduan.deskripsi, style = MaterialTheme.typography.bodyLarge)

                        uiState.pesanError?.let {
                            Text(it, color = MaterialTheme.colorScheme.error)
                        }

                        // Tombol hapus hanya muncul untuk pemilik aduan
                        if (aduan.penggunaId == uiState.idPengguna) {
                            OutlinedButton(
                                onClick = { onEdit(aduan.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Edit Aduan") }
                            Button(
                                onClick = { tampilkanDialogHapus = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("Hapus Aduan") }
                        }
                    }
            }
        }
    }

    // Kotak konfirmasi sebelum benar-benar menghapus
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