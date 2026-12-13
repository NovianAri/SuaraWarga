package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.daftarKategori
import com.novian.suarawarga.data.model.daftarStatus

@Composable
fun EditAduanScreen(
    id: Long,
    viewModel: AduanViewModel,
    onKembali: () -> Unit,
    onSelesai: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Data aduan sudah dimuat oleh layar Detail; kita pakai ulang di sini
    val aduan = uiState.aduanTerpilih?.takeIf { it.id == id }

    LaunchedEffect(id) {
        viewModel.resetStatus()
        if (uiState.aduanTerpilih?.id != id) viewModel.ambilDetailAduan(id)
    }

    // Kalau ViewModel bilang berhasil: reset status lalu kembali ke Detail
    LaunchedEffect(uiState.berhasilUbah) {
        if (uiState.berhasilUbah) {
            viewModel.resetStatus()
            onSelesai()
        }
    }

    Scaffold { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (aduan == null) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                FormEdit(
                    aduan = aduan,
                    sedangMengirim = uiState.sedangMengirim,
                    pesanError = uiState.pesanError,
                    onKembali = onKembali,
                    onSimpan = { judul, deskripsi, kategori, lokasi, status ->
                        viewModel.ubahAduan(id, judul, deskripsi, kategori, lokasi, status)
                    }
                )
            }
        }
    }
}

@Composable
private fun FormEdit(
    aduan: Aduan,
    sedangMengirim: Boolean,
    pesanError: String?,
    onKembali: () -> Unit,
    onSimpan: (String, String, String, String, String) -> Unit
) {
    // Isian form dimulai dari data aduan yang lama
    var judul by rememberSaveable { mutableStateOf(aduan.judul) }
    var deskripsi by rememberSaveable { mutableStateOf(aduan.deskripsi) }
    var lokasi by rememberSaveable { mutableStateOf(aduan.lokasi) }
    var kategori by rememberSaveable { mutableStateOf(aduan.kategori) }
    var status by rememberSaveable { mutableStateOf(aduan.status) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TextButton(onClick = onKembali) { Text("Kembali") }
        Text(
            text = "Edit Aduan",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul aduan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = { Text("Deskripsi") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lokasi,
            onValueChange = { lokasi = it },
            label = { Text("Lokasi") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Kategori", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(daftarKategori) { nama ->
                FilterChip(
                    selected = kategori == nama,
                    onClick = { kategori = nama },
                    label = { Text(nama) }
                )
            }
        }

        Text("Status", style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(daftarStatus) { nama ->
                FilterChip(
                    selected = status == nama,
                    onClick = { status = nama },
                    label = { Text(nama) }
                )
            }
        }

        pesanError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { onSimpan(judul, deskripsi, kategori, lokasi, status) },
            enabled = !sedangMengirim,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (sedangMengirim) {
                CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
            } else {
                Text("Simpan Perubahan")
            }
        }
    }
}