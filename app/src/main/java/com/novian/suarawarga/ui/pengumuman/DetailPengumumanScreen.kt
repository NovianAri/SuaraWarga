package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.ui.komponen.AvatarInisial
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.BarisMeta
import com.novian.suarawarga.ui.komponen.InfoKecil
import com.novian.suarawarga.ui.komponen.KartuSuara
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolGaris
import com.novian.suarawarga.ui.komponen.TombolIkon
import com.novian.suarawarga.ui.komponen.formatTanggal
import com.novian.suarawarga.ui.komponen.labelHitungMundur
import dev.vicart.compose.material.symbols.MaterialSymbols
import kotlinx.coroutines.launch

@Composable
fun DetailPengumumanScreen(
    id: Long,                          // Data yang DITERIMA dari DaftarPengumumanScreen
    pesanHasil: String?,               // Hasil yang dikirim balik dari EditPengumumanScreen
    onPesanDitampilkan: () -> Unit,
    onKembali: () -> Unit,
    onEdit: (id: Long) -> Unit,
    onBerhasilDihapus: (pesan: String) -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var tampilkanKonfirmasiHapus by rememberSaveable { mutableStateOf(false) }

    // Muat detail hanya jika belum ada (tidak diulang saat layar dirotasi)
    LaunchedEffect(id) {
        if (uiState.terpilih?.id != id) viewModel.muatDetail(id)
    }

    // Setelah kembali dari Edit: muat ulang detail & tampilkan pesan
    LaunchedEffect(pesanHasil) {
        if (pesanHasil != null) {
            viewModel.muatDetail(id)
            snackbarHostState.showSnackbar(pesanHasil)
            onPesanDitampilkan()
        }
    }

    LaunchedEffect(uiState.berhasilDihapus) {
        if (uiState.berhasilDihapus) {
            viewModel.resetStatus()
            onBerhasilDihapus("Pengumuman berhasil dihapus")
        }
    }

    val pengumuman = uiState.terpilih?.takeIf { it.id == id }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            BarAtas(judul = "Pengumuman", onKiri = onKembali) {
                if (pengumuman != null) {
                    // Bagikan: tersedia untuk semua pengguna
                    TombolIkon(
                        ikon = MaterialSymbols.SHARE,
                        deskripsi = "Bagikan pengumuman",
                        onKlik = { bagikanPengumuman(context, pengumuman) }
                    )
                    // Edit & Hapus hanya untuk pembuat pengumuman
                    if (viewModel.adalahMilikSaya(pengumuman)) {
                        TombolIkon(
                            ikon = MaterialSymbols.EDIT,
                            deskripsi = "Edit pengumuman",
                            onKlik = { onEdit(pengumuman.id) }
                        )
                        TombolIkon(
                            ikon = MaterialSymbols.DELETE,
                            deskripsi = "Hapus pengumuman",
                            warna = MaterialTheme.colorScheme.error,
                            aktif = !uiState.sedangMenyimpan,
                            onKlik = { tampilkanKonfirmasiHapus = true }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        when {
            pengumuman == null && uiState.pesanError != null -> TampilanError(
                pesan = uiState.pesanError ?: "",
                onCobaLagi = { viewModel.muatDetail(id) },
                modifier = Modifier.padding(innerPadding)
            )
            pengumuman == null -> TampilanMemuat(Modifier.padding(innerPadding))
            else -> {
                Column(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    BarisMeta(kategori = pengumuman.kategori)

                    Text(text = pengumuman.judul, style = MaterialTheme.typography.headlineSmall)

                    val nama = pengumuman.profil?.namaLengkap ?: "Warga"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarInisial(nama)
                        Text(
                            text = "  $nama · ${formatTanggal(pengumuman.dibuatPada)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    pengumuman.tanggalKegiatan?.let { tanggal ->
                        val hitungMundur = labelHitungMundur(tanggal)
                        KartuSuara {
                            InfoKecil(ikon = MaterialSymbols.CALENDAR_MONTH, teks = "Tanggal kegiatan")
                            Text(formatTanggal(tanggal), style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = hitungMundur ?: "Kegiatan sudah berlangsung",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hitungMundur != null) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            // Simpan ke kalender hanya untuk agenda yang belum lewat
                            if (hitungMundur != null) {
                                TombolGaris(
                                    teks = "Simpan ke kalender",
                                    ikon = MaterialSymbols.EVENT,
                                    onKlik = {
                                        if (!simpanKeKalender(context, pengumuman)) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Aplikasi kalender tidak ditemukan")
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(text = pengumuman.isi, style = MaterialTheme.typography.bodyLarge)

                    uiState.pesanError?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    // Aksi berisiko: konfirmasi tetap memakai TEKS, bukan ikon
    if (tampilkanKonfirmasiHapus) {
        AlertDialog(
            onDismissRequest = { tampilkanKonfirmasiHapus = false },
            title = { Text("Hapus pengumuman?") },
            text = { Text("Pengumuman yang dihapus tidak dapat dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    tampilkanKonfirmasiHapus = false
                    viewModel.hapus(id)
                }) { Text("Hapus", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { tampilkanKonfirmasiHapus = false }) { Text("Batal") }
            }
        )
    }
}