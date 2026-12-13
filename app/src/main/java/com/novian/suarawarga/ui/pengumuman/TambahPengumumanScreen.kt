package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.time.Instant
import java.time.ZoneOffset

@Composable
fun TambahPengumumanScreen(
    onBerhasil: (pesan: String) -> Unit, // Mengirim hasil kembali ke DaftarPengumumanScreen
    onBatal: () -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.berhasilDisimpan) {
        if (uiState.berhasilDisimpan) {
            viewModel.resetStatus()
            onBerhasil("Pengumuman berhasil dibuat")
        }
    }

    FormPengumuman(
        judulLayar = "Buat Pengumuman",
        teksTombol = "Terbitkan",
        sedangMenyimpan = uiState.sedangMenyimpan,
        pesanError = uiState.pesanError,
        onSimpan = { judul, isi, kategori, tanggal ->
            viewModel.simpan(id = null, judul, isi, kategori, tanggal) // id null = tambah baru
        },
        onBatal = onBatal
    )
}

// Form bersama untuk Tambah & Edit
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormPengumuman(
    judulLayar: String,
    teksTombol: String,
    sedangMenyimpan: Boolean,
    pesanError: String?,
    onSimpan: (judul: String, isi: String, kategori: String, tanggal: String?) -> Unit,
    onBatal: () -> Unit,
    judulAwal: String = "",
    isiAwal: String = "",
    kategoriAwal: String = DAFTAR_KATEGORI_PENGUMUMAN.first(),
    tanggalAwal: String? = null
) {
    var judul by rememberSaveable(judulAwal) { mutableStateOf(judulAwal) }
    var isi by rememberSaveable(isiAwal) { mutableStateOf(isiAwal) }
    var kategori by rememberSaveable(kategoriAwal) { mutableStateOf(kategoriAwal) }
    var tanggal by rememberSaveable(tanggalAwal) { mutableStateOf(tanggalAwal) }
    var tampilkanKalender by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(judulLayar) },
                navigationIcon = { TextButton(onClick = onBatal) { Text("Batal") } }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = judul,
                onValueChange = { judul = it },
                label = { Text("Judul") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DAFTAR_KATEGORI_PENGUMUMAN.forEach { item ->
                    FilterChip(
                        selected = kategori == item,
                        onClick = { kategori = item },
                        label = { Text(item) }
                    )
                }
            }

            OutlinedTextField(
                value = isi,
                onValueChange = { isi = it },
                label = { Text("Isi pengumuman") },
                minLines = 5,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(onClick = { tampilkanKalender = true }, modifier = Modifier.fillMaxWidth()) {
                Text(tanggal?.let { "📅 ${formatTanggal(it)}" } ?: "📅 Pilih tanggal kegiatan (opsional)")
            }
            if (tanggal != null) {
                TextButton(onClick = { tanggal = null }) { Text("Hapus tanggal") }
            }

            pesanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = { onSimpan(judul, isi, kategori, tanggal) },
                enabled = !sedangMenyimpan,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (sedangMenyimpan) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text(teksTombol)
                }
            }
        }
    }

    if (tampilkanKalender) {
        val stateKalender = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { tampilkanKalender = false },
            confirmButton = {
                TextButton(onClick = {
                    stateKalender.selectedDateMillis?.let { millis ->
                        // Ubah milidetik dari DatePicker menjadi format "2026-12-20"
                        tanggal = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC).toLocalDate().toString()
                    }
                    tampilkanKalender = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKalender = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = stateKalender)
        }
    }
}