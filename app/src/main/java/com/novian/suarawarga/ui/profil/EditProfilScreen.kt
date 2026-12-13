package com.novian.suarawarga.ui.profil

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.data.remote.kompresFoto
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolGaris
import com.novian.suarawarga.ui.komponen.TombolUtama
import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlinx.coroutines.launch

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
            BarAtas(
                judul = "Edit profil",
                onKiri = onBatal,
                ikonKiri = MaterialSymbols.CLOSE,
                deskripsiKiri = "Batal"
            )
        }
    ) { innerPadding ->
        if (profil == null) {
            TampilanMemuat(Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Pratinjau: foto baru dari galeri → foto lama dari Storage → inisial nama
            FotoProfil(url = fotoTerpilih ?: profil.fotoUrl, nama = profil.namaLengkap, ukuran = 120)

            TombolGaris(
                teks = if (fotoTerpilih == null) "Pilih foto" else "Ganti pilihan foto",
                ikon = MaterialSymbols.PHOTO_CAMERA,
                aktif = !sedangProses,
                onKlik = {
                    pemilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            OutlinedTextField(
                value = nama,
                onValueChange = { nama = it },
                label = { Text("Nama lengkap") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.pesanError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            TombolUtama(
                teks = "Simpan perubahan",
                memuat = sedangProses,
                modifier = Modifier.fillMaxWidth(),
                onKlik = {
                    scope.launch {
                        // Kompres foto di thread IO, lalu serahkan ke ViewModel
                        val bytes = fotoTerpilih?.let { uri ->
                            sedangMenyiapkanFoto = true
                            val hasil = kompresFoto(context.contentResolver, uri)
                            sedangMenyiapkanFoto = false
                            hasil
                        }
                        viewModel.simpan(nama, bytes)
                    }
                }
            )
        }
    }
}