package com.novian.suarawarga.ui.profil

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfilScreen(
    onBerhasil: (pesan: String) -> Unit,   // Mengirim hasil kembali ke ProfilScreen
    onBatal: () -> Unit,
    viewModel: ProfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { viewModel.muatAwal() }

    val profil = uiState.profil
    var nama by rememberSaveable(profil?.namaLengkap) { mutableStateOf(profil?.namaLengkap ?: "") }
    // Uri foto yang dipilih dari galeri (null = belum memilih foto baru)
    var fotoTerpilih by rememberSaveable { mutableStateOf<Uri?>(null) }
    var sedangMenyiapkanFoto by rememberSaveable { mutableStateOf(false) }

    // Photo Picker bawaan Android: tidak perlu izin akses penyimpanan
    val pemilihFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri -> if (uri != null) fotoTerpilih = uri }

    LaunchedEffect(uiState.berhasilDisimpan) {
        if (uiState.berhasilDisimpan) {
            viewModel.resetStatus()
            onBerhasil("Profil berhasil diperbarui")
        }
    }

    val sedangProses = uiState.sedangMenyimpan || sedangMenyiapkanFoto

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profil") },
                navigationIcon = { TextButton(onClick = onBatal) { Text("Batal") } }
            )
        }
    ) { innerPadding ->
        if (profil == null) {
            Box(Modifier.padding(innerPadding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pratinjau: foto baru dari galeri → foto lama dari Storage → inisial nama
            val gambar: Any? = fotoTerpilih ?: profil.fotoUrl
            if (gambar != null) {
                AsyncImage(
                    model = gambar,
                    contentDescription = "Pratinjau foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(140.dp).clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(profil.namaLengkap.take(1).uppercase(),
                        style = MaterialTheme.typography.displayMedium)
                }
            }

            OutlinedButton(
                onClick = {
                    pemilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !sedangProses
            ) {
                Text(if (fotoTerpilih == null) "📷 Pilih foto dari galeri" else "📷 Ganti pilihan foto")
            }

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama lengkap") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.pesanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Button(
                onClick = {
                    scope.launch {
                        // Baca & kompres foto di thread IO, lalu serahkan ke ViewModel
                        val bytes = fotoTerpilih?.let { uri ->
                            sedangMenyiapkanFoto = true
                            val hasil = bacaDanKompresFoto(context, uri)
                            sedangMenyiapkanFoto = false
                            hasil
                        }
                        viewModel.simpan(nama, bytes)
                    }
                },
                enabled = !sedangProses,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (sedangProses) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Simpan perubahan")
                }
            }
        }
    }
}

// Mengubah foto (bisa berukuran beberapa MB) menjadi JPEG maks. 1080px,
// agar upload cepat dan hemat kuota penyimpanan
private suspend fun bacaDanKompresFoto(context: Context, uri: Uri): ByteArray =
    withContext(Dispatchers.IO) {
        val asli = context.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it) }
            ?: error("Foto tidak dapat dibaca")
        val skala = minOf(1f, 1080f / maxOf(asli.width, asli.height))
        val kecil = if (skala < 1f) {
            Bitmap.createScaledBitmap(asli, (asli.width * skala).toInt(), (asli.height * skala).toInt(), true)
        } else asli
        ByteArrayOutputStream().use { output ->
            kecil.compress(Bitmap.CompressFormat.JPEG, 80, output)
            output.toByteArray()
        }
    }