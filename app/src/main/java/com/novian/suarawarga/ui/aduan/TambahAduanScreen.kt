package com.novian.suarawarga.ui.aduan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.novian.suarawarga.data.model.daftarKategori
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.Ikon
import com.novian.suarawarga.ui.komponen.KartuSuara
import com.novian.suarawarga.ui.komponen.TabFilter
import com.novian.suarawarga.ui.komponen.TombolGaris
import com.novian.suarawarga.ui.komponen.TombolUtama
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun TambahAduanScreen(
    viewModel: AduanViewModel,
    onSelesai: (pesan: String) -> Unit,   // Mengirim hasil kembali ke DaftarAduanScreen
    onBatal: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    // Isian form disimpan di sini; rememberSaveable = tidak hilang saat layar diputar
    var judul by rememberSaveable { mutableStateOf("") }
    var deskripsi by rememberSaveable { mutableStateOf("") }
    var lokasi by rememberSaveable { mutableStateOf("") }
    var kategori by rememberSaveable { mutableStateOf("") }
    var uriFoto by rememberSaveable { mutableStateOf<Uri?>(null) }

    // Pemilih foto bawaan Android (tidak perlu izin)
    val pilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) uriFoto = uri }
    val bukaGaleri = {
        pilihFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    // Saat dibuka, bersihkan sisa error dari layar sebelumnya
    LaunchedEffect(Unit) { viewModel.resetStatus() }

    // Kalau ViewModel bilang berhasil: reset status lalu kembali ke daftar
    LaunchedEffect(uiState.berhasilTambah) {
        if (uiState.berhasilTambah) {
            viewModel.resetStatus()
            onSelesai("Aduan berhasil dikirim")
        }
    }

    Scaffold(
        topBar = {
            BarAtas(
                judul = "Lapor aduan",
                onKiri = onBatal,
                ikonKiri = MaterialSymbols.CLOSE,
                deskripsiKiri = "Batal"
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Foto bukti: kotak ajakan jika belum ada, pratinjau jika sudah dipilih
            if (uriFoto == null) {
                KartuSuara(onKlik = bukaGaleri) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Ikon(ikon = MaterialSymbols.ADD_A_PHOTO, warna = MaterialTheme.colorScheme.tertiary)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text("Tambahkan foto bukti", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Opsional, tetapi membantu petugas memahami masalahnya",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                AsyncImage(
                    model = uriFoto,
                    contentDescription = "Foto yang dipilih",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MaterialTheme.shapes.large)
                )
                TombolGaris(teks = "Ganti foto", ikon = MaterialSymbols.PHOTO_CAMERA, onKlik = bukaGaleri)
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
                label = { Text("Lokasi (mis. RT 03 RW 02)") },
                leadingIcon = { Ikon(ikon = MaterialSymbols.LOCATION_ON) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = deskripsi,
                onValueChange = { deskripsi = it },
                label = { Text("Ceritakan masalahnya") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.pesanError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            TombolUtama(
                teks = "Kirim aduan",
                onKlik = { viewModel.tambahAduan(judul, deskripsi, kategori, lokasi, uriFoto) },
                memuat = uiState.sedangMengirim,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}