package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.daftarKategori
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember

@Composable
fun DaftarAduanScreen(
    viewModel: AduanViewModel,
    onTambahAduan: () -> Unit,
    onAduanDipilih: (Long) -> Unit,
    onAduanSaya: () -> Unit = {},
    pesanHasil: String? = null,            // Hasil yang dikirim balik dari TambahAduanScreen
    onPesanDitampilkan: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    // Ambil data terbaru setiap kali layar ini ditampilkan
    LaunchedEffect(Unit) { viewModel.ambilDaftarAduan() }

    // Saat menerima hasil dari TambahAduanScreen: tampilkan pesan
    LaunchedEffect(pesanHasil) {
        if (pesanHasil != null) {
            snackbarHostState.showSnackbar(pesanHasil)
            onPesanDitampilkan()
        }
    }

    DaftarAduanContent(
        uiState = uiState,
        onPilihKategori = viewModel::pilihKategori,
        onCobaLagi = viewModel::ambilDaftarAduan,
        onTambahAduan = onTambahAduan,
        onAduanDipilih = onAduanDipilih,
        onAduanSaya = onAduanSaya,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun DaftarAduanContent(
    uiState: AduanUiState,
    onPilihKategori: (String?) -> Unit,
    onCobaLagi: () -> Unit,
    onTambahAduan: () -> Unit,
    onAduanDipilih: (Long) -> Unit,
    onAduanSaya: () -> Unit = {},
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambahAduan) {
                Text("+", style = MaterialTheme.typography.headlineMedium)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Daftar Aduan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = onAduanSaya) { Text("Aduan Saya") }
            }

            // Filter kategori, bisa digeser ke samping
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.kategoriDipilih == null,
                        onClick = { onPilihKategori(null) },
                        label = { Text("Semua") }
                    )
                }
                items(daftarKategori) { kategori ->
                    FilterChip(
                        selected = uiState.kategoriDipilih == kategori,
                        onClick = { onPilihKategori(kategori) },
                        label = { Text(kategori) }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.sedangMemuat && uiState.daftarAduan.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    uiState.pesanError != null && uiState.daftarAduan.isEmpty() ->
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(uiState.pesanError.orEmpty())
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = onCobaLagi) { Text("Coba lagi") }
                        }

                    uiState.daftarAduan.isEmpty() ->
                        Text("Belum ada aduan", Modifier.align(Alignment.Center))

                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.daftarAduan, key = { it.id }) { aduan ->
                            AduanItem(aduan = aduan, onClick = { onAduanDipilih(aduan.id) })
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DaftarAduanPreview() {
    SuaraWargaTheme {
        DaftarAduanContent(
            uiState = AduanUiState(
                daftarAduan = listOf(
                    Aduan(1, "", "Jalan berlubang di depan SD", "", "Infrastruktur", "RT 03 RW 02", null, "Dilaporkan", ""),
                    Aduan(2, "", "Sampah menumpuk di pasar", "", "Kebersihan", "Pasar Induk", null, "Diproses", ""),
                    Aduan(3, "", "Lampu jalan mati", "", "Keamanan", "Jl. Melati", null, "Selesai", "")
                )
            ),
            onPilihKategori = {},
            onCobaLagi = {},
            onTambahAduan = {},
            onAduanDipilih = {}
        )
    }
}