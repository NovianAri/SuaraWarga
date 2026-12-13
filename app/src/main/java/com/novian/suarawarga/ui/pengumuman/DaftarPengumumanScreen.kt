package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.data.model.ProfilRingkas
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DaftarPengumumanScreen(
    modifier: Modifier = Modifier,
    pesanHasil: String?,             // Hasil yang dikirim balik dari Tambah/Edit/Hapus
    onPesanDitampilkan: () -> Unit,
    onBukaDetail: (id: Long) -> Unit,
    onTambah: () -> Unit,
    onKePengumumanSaya: () -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val stateList = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { viewModel.muatAwal() }

    // Saat menerima hasil dari screen lain: muat ulang daftar, lalu tampilkan pesan
    LaunchedEffect(pesanHasil) {
        if (pesanHasil != null) {
            viewModel.muatDaftar()
            snackbarHostState.showSnackbar(pesanHasil)
            onPesanDitampilkan()
        }
    }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pengumuman Kelurahan") },
                windowInsets = WindowInsets(0),
                actions = {
                    TextButton(onClick = onKePengumumanSaya) { Text("Milik Saya") }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onTambah) { Text("+ Buat") }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            // LazyRow: filter kategori
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.kategoriTerpilih == null,
                        onClick = { viewModel.pilihKategori(null) },
                        label = { Text("Semua") }
                    )
                }
                items(DAFTAR_KATEGORI_PENGUMUMAN) { kategori ->
                    FilterChip(
                        selected = uiState.kategoriTerpilih == kategori,
                        onClick = { viewModel.pilihKategori(kategori) },
                        label = { Text(kategori) }
                    )
                }
            }

            when {
                uiState.sedangMemuat && uiState.daftar.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                uiState.pesanError != null && uiState.daftar.isEmpty() -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(uiState.pesanError ?: "", color = MaterialTheme.colorScheme.error)
                        Button(onClick = { viewModel.muatDaftar() }) { Text("Coba lagi") }
                    }
                }
                uiState.daftar.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada pengumuman")
                    }
                }
                else -> {
                    // LazyColumn: daftar pengumuman
                    LazyColumn(
                        state = stateList,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.daftar, key = { it.id }) { pengumuman ->
                            PengumumanItem(
                                pengumuman = pengumuman,
                                onKlik = { onBukaDetail(pengumuman.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ItemView: satu baris di dalam LazyColumn
@Composable
fun PengumumanItem(pengumuman: Pengumuman, onKlik: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onKlik() }) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistChip(onClick = onKlik, label = { Text(pengumuman.kategori) })
                pengumuman.tanggalKegiatan?.let {
                    Text("📅 ${formatTanggal(it)}", style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(
                text = pengumuman.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = pengumuman.isi,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "oleh ${pengumuman.profil?.namaLengkap ?: "Warga"} · ${formatTanggal(pengumuman.dibuatPada)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// "2026-12-20" atau "2026-12-13T04:12:33+00:00" → "20 Des 2026"
fun formatTanggal(teks: String): String = try {
    LocalDate.parse(teks.take(10))
        .format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("id-ID")))
} catch (e: Exception) {
    teks
}

@Preview(showBackground = true)
@Composable
private fun PreviewPengumumanItem() {
    SuaraWargaTheme {
        PengumumanItem(
            pengumuman = Pengumuman(
                id = 1,
                penggunaId = "contoh",
                judul = "Kerja Bakti Membersihkan Saluran Air",
                isi = "Diharapkan seluruh warga RT 03 hadir membawa peralatan kebersihan masing-masing.",
                kategori = "Kegiatan",
                tanggalKegiatan = "2026-12-20",
                dibuatPada = "2026-12-13T04:00:00+00:00",
                profil = ProfilRingkas("Novian")
            ),
            onKlik = {}
        )
    }
}