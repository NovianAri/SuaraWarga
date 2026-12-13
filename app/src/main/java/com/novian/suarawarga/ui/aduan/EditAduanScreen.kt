package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.daftarKategori
import com.novian.suarawarga.data.model.daftarStatus
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.Ikon
import com.novian.suarawarga.ui.komponen.TabFilter
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolUtama
import dev.vicart.compose.material.symbols.MaterialSymbols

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

    Scaffold(
        topBar = {
            BarAtas(
                judul = "Edit aduan",
                onKiri = onKembali,
                ikonKiri = MaterialSymbols.CLOSE,
                deskripsiKiri = "Batal"
            )
        }
    ) { innerPadding ->
        if (aduan == null) {
            TampilanMemuat(Modifier.padding(innerPadding))
        } else {
            FormEdit(
                aduan = aduan,
                sedangMengirim = uiState.sedangMengirim,
                pesanError = uiState.pesanError,
                modifier = Modifier.padding(innerPadding),
                onSimpan = { judul, deskripsi, kategori, lokasi, status ->
                    viewModel.ubahAduan(id, judul, deskripsi, kategori, lokasi, status)
                }
            )
        }
    }
}

@Composable
private fun FormEdit(
    aduan: Aduan,
    sedangMengirim: Boolean,
    pesanError: String?,
    modifier: Modifier,
    onSimpan: (String, String, String, String, String) -> Unit
) {
    // Isian form dimulai dari data aduan yang lama
    var judul by rememberSaveable { mutableStateOf(aduan.judul) }
    var deskripsi by rememberSaveable { mutableStateOf(aduan.deskripsi) }
    var lokasi by rememberSaveable { mutableStateOf(aduan.lokasi) }
    var kategori by rememberSaveable { mutableStateOf(aduan.kategori) }
    var status by rememberSaveable { mutableStateOf(aduan.status) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Status tindak lanjut diletakkan paling atas: ini yang paling sering diubah
        Column {
            Text("Status", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row {
                daftarStatus.forEach { nama ->
                    TabFilter(nama, status == nama) { status = nama }
                }
            }
        }

        Column {
            Text("Kategori", style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                daftarKategori.forEach { nama ->
                    TabFilter(nama, kategori == nama) { kategori = nama }
                }
            }
        }

        OutlinedTextField(
            value = judul,
            onValueChange = { judul = it },
            label = { Text("Judul aduan") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = lokasi,
            onValueChange = { lokasi = it },
            label = { Text("Lokasi") },
            leadingIcon = { Ikon(ikon = MaterialSymbols.LOCATION_ON) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = deskripsi,
            onValueChange = { deskripsi = it },
            label = { Text("Deskripsi") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth()
        )

        pesanError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        TombolUtama(
            teks = "Simpan perubahan",
            onKlik = { onSimpan(judul, deskripsi, kategori, lokasi, status) },
            memuat = sedangMengirim,
            modifier = Modifier.fillMaxWidth()
        )
    }
}