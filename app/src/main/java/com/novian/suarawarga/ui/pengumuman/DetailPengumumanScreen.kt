package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailPengumumanScreen(
    id: Long,                          // Data yang DITERIMA dari DaftarPengumumanScreen
    pesanHasil: String?,               // Hasil yang dikirim balik dari EditPengumumanScreen
    onPesanDitampilkan: () -> Unit,
    onKembali: () -> Unit,
    onEdit: (id: Long) -> Unit,
    onBerhasilDihapus: (pesan: String) -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var tampilkanKonfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    // Muat detail hanya jika belum ada (tidak diulang saat layar dirotasi)
    LaunchedEffect(id) {
        if (uiState.terpilih?.id != id) viewModel.muatDetail(id)
    }

    // Setelah kembali dari Edit: muat ulang detail & tampilkan pesan
    LaunchedEffect(pesanHasil) {
        if (pesanHasil != null) {
            viewModel.muatDetail(id)
            snackbarHostState.showSnackbar(pesanHasil)
            onPesanDitampilkan()
        }
    }

    LaunchedEffect(uiState.berhasilDihapus) {
        if (uiState.berhasilDihapus) {
            viewModel.resetStatus()
            onBerhasilDihapus("Pengumuman berhasil dihapus")
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Pengumuman") },
                navigationIcon = { TextButton(onClick = onKembali) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        val pengumuman = uiState.terpilih

        when {
            pengumuman == null && uiState.pesanError != null -> {
                Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(uiState.pesanError ?: "", color = MaterialTheme.colorScheme.error)
                }
            }
            pengumuman == null || pengumuman.id != id -> {
                Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AssistChip(onClick = {}, label = { Text(pengumuman.kategori) })

                    Text(
                        text = pengumuman.judul,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    pengumuman.tanggalKegiatan?.let {
                        Text("📅 Tanggal kegiatan: ${formatTanggal(it)}",
                            style = MaterialTheme.typography.titleSmall)
                    }

                    Text(
                        text = "Diterbitkan oleh ${pengumuman.profil?.namaLengkap ?: "Warga"} · ${formatTanggal(pengumuman.dibuatPada)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider()

                    Text(text = pengumuman.isi, style = MaterialTheme.typography.bodyLarge)

                    uiState.pesanError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }

                    // Tombol Edit & Hapus hanya untuk pembuat pengumuman
                    if (viewModel.adalahMilikSaya(pengumuman)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onEdit(pengumuman.id) },
                                modifier = Modifier.weight(1f)
                            ) { Text("Edit") }

                            Button(
                                onClick = { tampilkanKonfirmasiHapus = true },
                                enabled = !uiState.sedangMenyimpan,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.weight(1f)
                            ) { Text("Hapus") }
                        }
                    }
                }
            }
        }
    }

    if (tampilkanKonfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { tampilkanKonfirmasiHapus = false },
            title = { Text("Hapus pengumuman?") },
            text = { Text("Pengumuman yang dihapus tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanKonfirmasiHapus = false
                    viewModel.hapus(id)
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKonfirmasiHapus = false }) { Text("Batal") }
            }
        )
    }
}