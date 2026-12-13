package com.novian.suarawarga.ui.profil

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.novian.suarawarga.ui.autentikasi.AutentikasiViewModel
import com.novian.suarawarga.ui.komponen.HeaderLayar
import com.novian.suarawarga.ui.komponen.Ikon
import com.novian.suarawarga.ui.komponen.InfoKecil
import com.novian.suarawarga.ui.komponen.ItemGrup
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolGaris
import com.novian.suarawarga.ui.komponen.formatTanggal
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun ProfilScreen(
    modifier: Modifier = Modifier,
    pesanHasil: String?,              // Hasil yang dikirim balik dari EditProfilScreen
    onPesanDitampilkan: () -> Unit,
    onEditProfil: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfilViewModel = viewModel(),
    autentikasiViewModel: AutentikasiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.muatAwal() }

    // Setelah kembali dari EditProfil: muat ulang profil & tampilkan pesan
    LaunchedEffect(pesanHasil) {
        if (pesanHasil != null) {
            viewModel.muatProfil()
            snackbarHostState.showSnackbar(pesanHasil)
            onPesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0), // inset sudah ditangani BerandaScreen
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { HeaderLayar(judul = "Profil", subjudul = "Akun SuaraWarga kamu") }
    ) { innerPadding ->
        val profil = uiState.profil

        when {
            profil == null && uiState.sedangMemuat -> TampilanMemuat(Modifier.padding(innerPadding))
            profil == null -> TampilanError(
                pesan = uiState.pesanError ?: "Profil tidak ditemukan",
                onCobaLagi = { viewModel.muatProfil() },
                modifier = Modifier.padding(innerPadding)
            )
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Identitas: foto kotak + nama + email
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FotoProfil(url = profil.fotoUrl, nama = profil.namaLengkap, ukuran = 80)
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(profil.namaLengkap, style = MaterialTheme.typography.titleLarge)
                            Text(
                                uiState.email ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Informasi akun: daftar berkelompok
                    Column {
                        ItemGrup(indeks = 0, jumlah = 2) {
                            InfoKecil(ikon = MaterialSymbols.MAIL, teks = "Email")
                            Text(uiState.email ?: "-", style = MaterialTheme.typography.bodyLarge)
                        }
                        ItemGrup(indeks = 1, jumlah = 2) {
                            InfoKecil(ikon = MaterialSymbols.CALENDAR_MONTH, teks = "Bergabung sejak")
                            Text(formatTanggal(profil.dibuatPada), style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    TombolGaris(
                        teks = "Edit profil",
                        ikon = MaterialSymbols.EDIT,
                        onKlik = onEditProfil,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Aksi keluar: teks merah berikon, tidak mendominasi layar
                    TextButton(
                        onClick = { autentikasiViewModel.logout(onSelesai = onLogout) },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Ikon(
                            ikon = MaterialSymbols.LOGOUT,
                            ukuran = 18.dp,
                            warna = MaterialTheme.colorScheme.error
                        )
                        Text("  Keluar", color = MaterialTheme.colorScheme.error)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

// Foto profil berbentuk kotak bersudut; inisial nama jika belum ada foto.
// Dipakai juga oleh EditProfilScreen.
@Composable
fun FotoProfil(url: Any?, nama: String, ukuran: Int) {
    val modifier = Modifier
        .size(ukuran.dp)
        .clip(MaterialTheme.shapes.large)
    if (url != null) {
        AsyncImage(
            model = url,
            contentDescription = "Foto profil",
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                nama.take(1).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}