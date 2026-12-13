package com.novian.suarawarga.ui.pengumuman

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.data.model.ProfilRingkas
import com.novian.suarawarga.ui.komponen.AvatarInisial
import com.novian.suarawarga.ui.komponen.BarisMeta
import com.novian.suarawarga.ui.komponen.HeaderLayar
import com.novian.suarawarga.ui.komponen.Ikon
import com.novian.suarawarga.ui.komponen.ItemGrup
import com.novian.suarawarga.ui.komponen.TabFilter
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanKosong
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import com.novian.suarawarga.ui.komponen.TombolHeader
import com.novian.suarawarga.ui.komponen.TombolIkon
import com.novian.suarawarga.ui.komponen.formatTanggal
import com.novian.suarawarga.ui.komponen.labelHitungMundur
import com.novian.suarawarga.ui.theme.SuaraWargaTheme
import dev.vicart.compose.material.symbols.MaterialSymbols

@OptIn(ExperimentalFoundationApi::class)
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
    val focusManager = LocalFocusManager.current
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Teks pencarian disimpan di layar agar kursor tidak "loncat" saat mengetik cepat.
    // ViewModel menerima salinannya untuk query ke Supabase.
    var teksCari by rememberSaveable { mutableStateOf(uiState.kataKunci) }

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
            HeaderLayar(judul = "Pengumuman", subjudul = "Kabar dan agenda kelurahan") {
                TextButton(onClick = onKePengumumanSaya) { Text("Milik saya") }
                TombolHeader(teks = "Tulis", ikon = MaterialSymbols.ADD, onKlik = onTambah)
            }
        }
    ) { innerPadding ->
        // Seluruh isi berada di satu LazyColumn: kolom cari & tab ikut ter-scroll,
        // sehingga di landscape ruang untuk daftar tidak habis dimakan bagian atas.
        LazyColumn(
            state = stateList,
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item(key = "cari") {
                KolomCari(
                    teks = teksCari,
                    onUbah = {
                        teksCari = it
                        viewModel.ubahKataKunci(it)
                    },
                    onSelesai = { focusManager.clearFocus() },
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            item(key = "kategori") {
                Column {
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
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Garis loading tipis: daftar lama tetap terlihat selama mencari
                    if (uiState.sedangMemuat && uiState.daftar.isNotEmpty()) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(2.dp))
                    } else {
                        Spacer(Modifier.height(2.dp))
                    }
                }
            }

            when {
                uiState.sedangMemuat && uiState.daftar.isEmpty() -> item(key = "status") {
                    TampilanMemuat(
                        modifier = if (landscape) Modifier.padding(32.dp)
                        else Modifier.fillParentMaxHeight(0.7f)
                    )
                }

                uiState.pesanError != null && uiState.daftar.isEmpty() -> item(key = "status") {
                    TampilanError(
                        pesan = uiState.pesanError ?: "",
                        onCobaLagi = { viewModel.muatDaftar() },
                        modifier = if (landscape) Modifier else Modifier.fillParentMaxHeight(0.7f)
                    )
                }

                uiState.daftar.isEmpty() && teksCari.isNotBlank() -> item(key = "status") {
                    TampilanKosong(
                        ikon = MaterialSymbols.SEARCH_OFF,
                        judul = "Tidak ada hasil untuk \"${teksCari.trim()}\"",
                        pesan = "Coba kata lain atau pilih kategori Semua.",
                        modifier = if (landscape) Modifier else Modifier.fillParentMaxHeight(0.7f)
                    )
                }

                uiState.daftar.isEmpty() -> item(key = "status") {
                    TampilanKosong(
                        ikon = MaterialSymbols.CAMPAIGN,
                        judul = uiState.kategoriTerpilih
                            ?.let { "Belum ada pengumuman ${it.lowercase()}" }
                            ?: "Belum ada pengumuman",
                        pesan = "Kabar penting untuk warga akan muncul di sini.",
                        teksAksi = "Tulis pengumuman",
                        onAksi = onTambah,
                        modifier = if (landscape) Modifier else Modifier.fillParentMaxHeight(0.7f)
                    )
                }

                else -> {
                    // Tiap kelompok punya header yang menempel saat di-scroll
                    uiState.kelompok.forEach { kelompok ->
                        stickyHeader(key = "header-${kelompok.judul}") {
                            HeaderKelompok(judul = kelompok.judul, jumlah = kelompok.daftar.size)
                        }
                        itemsIndexed(kelompok.daftar, key = { _, item -> item.id }) { indeks, pengumuman ->
                            Box(Modifier.padding(horizontal = 20.dp)) {
                                PengumumanItem(
                                    pengumuman = pengumuman,
                                    indeks = indeks,
                                    jumlah = kelompok.daftar.size,
                                    onKlik = { onBukaDetail(pengumuman.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KolomCari(
    teks: String,
    onUbah: (String) -> Unit,
    onSelesai: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = teks,
        onValueChange = onUbah,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text("Cari judul atau isi pengumuman") },
        leadingIcon = { Ikon(ikon = MaterialSymbols.SEARCH) },
        trailingIcon = {
            if (teks.isNotEmpty()) {
                TombolIkon(
                    ikon = MaterialSymbols.CLOSE,
                    deskripsi = "Hapus pencarian",
                    warna = MaterialTheme.colorScheme.onSurfaceVariant,
                    onKlik = { onUbah("") }
                )
            }
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSelesai() })
    )
}

// Judul kelompok. Latarnya solid & selebar layar agar item yang lewat di bawahnya tertutup.
@Composable
private fun HeaderKelompok(judul: String, jumlah: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(judul, style = MaterialTheme.typography.titleSmall)
        Text(
            "  $jumlah",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
    // Agenda mendatang: "20 Des 2026 · 7 hari lagi"; agenda lewat: "Acara 1 Des 2026"
    val keterangan = pengumuman.tanggalKegiatan?.let { tanggal ->
        labelHitungMundur(tanggal)?.let { "${formatTanggal(tanggal)} · $it" }
            ?: "Acara ${formatTanggal(tanggal)}"
    }
    ItemGrup(indeks = indeks, jumlah = jumlah, onKlik = onKlik) {
        BarisMeta(kategori = pengumuman.kategori, keterangan = keterangan)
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
        Column {
            HeaderKelompok(judul = "Agenda mendatang", jumlah = 2)
            Column(Modifier.padding(horizontal = 20.dp)) {
                PengumumanItem(contoh, onKlik = {}, indeks = 0, jumlah = 2)
                PengumumanItem(
                    contoh.copy(id = 2, judul = "Pengurusan KTP Ditutup Sementara",
                        kategori = "Layanan", tanggalKegiatan = null),
                    onKlik = {}, indeks = 1, jumlah = 2
                )
            }
        }
    }
}