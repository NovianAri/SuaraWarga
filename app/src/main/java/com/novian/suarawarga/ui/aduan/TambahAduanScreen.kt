package com.novian.suarawarga.ui.aduan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.novian.suarawarga.data.model.daftarKategori

@Composable
fun TambahAduanScreen(
    viewModel: AduanViewModel,
    onSelesai: (pesan: String) -> Unit   // Mengirim hasil kembali ke DaftarAduanScreen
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

    // Saat dibuka, bersihkan sisa error dari layar sebelumnya
    LaunchedEffect(Unit) { viewModel.resetStatus() }

    // Kalau ViewModel bilang berhasil: reset status lalu kembali ke daftar
    LaunchedEffect(uiState.berhasilTambah) {
        if (uiState.berhasilTambah) {
            viewModel.resetStatus()
            onSelesai("Aduan berhasil dikirim")
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Tambah Aduan",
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
                label = { Text("Lokasi (mis. RT 03 RW 02)") },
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

            Text("Foto (opsional)", style = MaterialTheme.typography.labelLarge)
            if (uriFoto != null) {
                AsyncImage(
                    model = uriFoto,
                    contentDescription = "Foto yang dipilih",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
            }
            OutlinedButton(
                onClick = {
                    pilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (uriFoto == null) "Pilih foto dari galeri" else "Ganti foto")
            }

            uiState.pesanError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.tambahAduan(judul, deskripsi, kategori, lokasi, uriFoto) },
                enabled = !uiState.sedangMengirim,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (uiState.sedangMengirim) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Kirim Aduan")
                }
            }
        }
    }
}