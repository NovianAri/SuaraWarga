package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.data.model.ProfilRingkas
import com.novian.suarawarga.ui.komponen.AvatarInisial
import com.novian.suarawarga.ui.komponen.BarisMeta
import com.novian.suarawarga.ui.komponen.HeaderLayar
import com.novian.suarawarga.ui.komponen.ItemGrup
import com.novian.suarawarga.ui.komponen.TabFilter
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanKosong
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolHeader
import com.novian.suarawarga.ui.komponen.formatTanggal
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import dev.vicart.compose.material.symbols.MaterialSymbols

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
    val stateList = rememberLazyListState()          // posisi scroll tersimpan saat rotasi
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
        contentWindowInsets = WindowInsets(0), // inset sudah ditangani BerandaScreen
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            HeaderLayar(judul = "Pengumuman", subjudul = "Kabar terbaru dari kelurahan") {
                TextButton(onClick = onKePengumumanSaya) { Text("Milik saya") }
                TombolHeader(teks = "Tulis", ikon = MaterialSymbols.ADD, onKlik = onTambah)
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {

            // LazyRow: filter kategori berupa tab bergaris bawah
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
            ) {
                item {
                    TabFilter("Semua", uiState.kategoriTerpilih == null) {
                        viewModel.pilihKategori(null)
                    }
                }
                items(DAFTAR_KATEGORI_PENGUMUMAN) { kategori ->
                    TabFilter(kategori, uiState.kategoriTerpilih == kategori) {
                        viewModel.pilihKategori(kategori)
                    }
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(bottom = 12.dp),
                color = MaterialTheme.colorScheme.outlineVariant
            )

            when {
                uiState.sedangMemuat && uiState.daftar.isEmpty() -> TampilanMemuat()

                uiState.pesanError != null && uiState.daftar.isEmpty() ->
                    TampilanError(pesan = uiState.pesanError ?: "", onCobaLagi = { viewModel.muatDaftar() })

                uiState.daftar.isEmpty() -> TampilanKosong(
                    ikon = MaterialSymbols.CAMPAIGN,
                    judul = uiState.kategoriTerpilih
                        ?.let { "Belum ada pengumuman ${it.lowercase()}" }
                        ?: "Belum ada pengumuman",
                    pesan = "Kabar penting untuk warga akan muncul di sini.",
                    teksAksi = "Tulis pengumuman",
                    onAksi = onTambah
                )

                else -> {
                    // LazyColumn: semua item menyatu dalam satu kelompok
                    LazyColumn(
                        state = stateList,
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp)
                    ) {
                        itemsIndexed(uiState.daftar, key = { _, item -> item.id }) { indeks, pengumuman ->
                            PengumumanItem(
                                pengumuman = pengumuman,
                                indeks = indeks,
                                jumlah = uiState.daftar.size,
                                onKlik = { onBukaDetail(pengumuman.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ItemView: satu baris di dalam kelompok daftar.
// indeks & jumlah menentukan sudut membulat (atas/bawah) dan garis pemisah.
@Composable
fun PengumumanItem(
    pengumuman: Pengumuman,
    onKlik: () -> Unit,
    indeks: Int = 0,
    jumlah: Int = 1
) {
    ItemGrup(indeks = indeks, jumlah = jumlah, onKlik = onKlik) {
        BarisMeta(
            kategori = pengumuman.kategori,
            keterangan = pengumuman.tanggalKegiatan?.let { "Acara ${formatTanggal(it)}" }
        )
        Text(
            text = pengumuman.judul,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = pengumuman.isi,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        val nama = pengumuman.profil?.namaLengkap ?: "Warga"
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarInisial(nama)
            Text(
                text = "  $nama · ${formatTanggal(pengumuman.dibuatPada)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAF6F1)
@Composable
private fun PreviewPengumumanItem() {
    val contoh = Pengumuman(
        id = 1,
        penggunaId = "contoh",
        judul = "Kerja Bakti Membersihkan Saluran Air",
        isi = "Diharapkan seluruh warga RT 03 hadir membawa peralatan kebersihan masing-masing.",
        kategori = "Kegiatan",
        tanggalKegiatan = "2026-12-20",
        dibuatPada = "2026-12-13T04:00:00+00:00",
        profil = ProfilRingkas("Novian")
    )
    SuaraWargaTheme {
        Column(Modifier.padding(20.dp)) {
            PengumumanItem(contoh, onKlik = {}, indeks = 0, jumlah = 2)
            PengumumanItem(
                contoh.copy(id = 2, judul = "Pengurusan KTP Ditutup Sementara",
                    kategori = "Layanan", tanggalKegiatan = null),
                onKlik = {}, indeks = 1, jumlah = 2
            )
        }
    }
}