package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.daftarKategori
import com.novian.suarawarga.ui.komponen.HeaderLayar
import com.novian.suarawarga.ui.komponen.TabFilter
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanKosong
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolHeader
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import dev.vicart.compose.material.symbols.MaterialSymbols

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

// Dipisah dari DaftarAduanScreen agar bisa ditampilkan di @Preview tanpa ViewModel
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
    val stateList = rememberLazyListState()   // posisi scroll tersimpan saat rotasi

    Scaffold(
        contentWindowInsets = WindowInsets(0),   // inset sudah ditangani BerandaScreen
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HeaderLayar(judul = "Aduan warga", subjudul = "Laporkan masalah di sekitarmu") {
                TextButton(onClick = onAduanSaya) { Text("Aduan saya") }
                TombolHeader(teks = "Lapor", ikon = MaterialSymbols.ADD, onKlik = onTambahAduan)
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            // LazyRow: filter kategori berupa tab bergaris bawah
            LazyRow(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)) {
                item {
                    TabFilter("Semua", uiState.kategoriDipilih == null) { onPilihKategori(null) }
                }
                items(daftarKategori) { kategori ->
                    TabFilter(kategori, uiState.kategoriDipilih == kategori) { onPilihKategori(kategori) }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            when {
                uiState.sedangMemuat && uiState.daftarAduan.isEmpty() -> TampilanMemuat()

                uiState.pesanError != null && uiState.daftarAduan.isEmpty() ->
                    TampilanError(pesan = uiState.pesanError, onCobaLagi = onCobaLagi)

                uiState.daftarAduan.isEmpty() -> TampilanKosong(
                    ikon = MaterialSymbols.REPORT,
                    judul = "Belum ada aduan",
                    pesan = "Lihat jalan rusak, sampah menumpuk, atau lampu mati? Laporkan di sini.",
                    teksAksi = "Buat laporan",
                    onAksi = onTambahAduan
                )

                // LazyColumn: semua aduan menyatu dalam satu kelompok
                else -> LazyColumn(
                    state = stateList,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp)
                ) {
                    itemsIndexed(uiState.daftarAduan, key = { _, item -> item.id }) { indeks, aduan ->
                        AduanItem(
                            aduan = aduan,
                            onClick = { onAduanDipilih(aduan.id) },
                            indeks = indeks,
                            jumlah = uiState.daftarAduan.size
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F1)
@Composable
private fun DaftarAduanPreview() {
    SuaraWargaTheme {
        DaftarAduanContent(
            uiState = AduanUiState(
                daftarAduan = listOf(
                    Aduan(1, "", "Jalan berlubang di depan SD", "", "Infrastruktur", "RT 03 RW 02", null, "Dilaporkan", "2026-12-13"),
                    Aduan(2, "", "Sampah menumpuk di pasar", "", "Kebersihan", "Pasar Induk", null, "Diproses", "2026-12-12"),
                    Aduan(3, "", "Lampu jalan mati", "", "Keamanan", "Jl. Melati", null, "Selesai", "2026-12-10")
                )
            ),
            onPilihKategori = {},
            onCobaLagi = {},
            onTambahAduan = {},
            onAduanDipilih = {}
        )
    }
}