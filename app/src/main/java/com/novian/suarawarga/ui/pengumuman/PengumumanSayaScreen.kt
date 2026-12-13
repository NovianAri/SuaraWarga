package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanKosong
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun PengumumanSayaScreen(
    onKembali: () -> Unit,
    onBukaDetail: (id: Long) -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val stateList = rememberLazyListState()

    // Dimuat setiap kali screen tampil, termasuk saat kembali dari Detail
    // (setelah edit/hapus), sehingga daftar selalu terbaru
    LaunchedEffect(Unit) { viewModel.muatMilikSaya() }

    Scaffold(
        topBar = { BarAtas(judul = "Pengumuman saya", onKiri = onKembali) }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            uiState.sedangMemuat && uiState.daftar.isEmpty() -> TampilanMemuat(modifier)

            uiState.pesanError != null && uiState.daftar.isEmpty() -> TampilanError(
                pesan = uiState.pesanError ?: "",
                onCobaLagi = { viewModel.muatMilikSaya() },
                modifier = modifier
            )

            uiState.daftar.isEmpty() -> TampilanKosong(
                ikon = MaterialSymbols.EDIT_NOTE,
                judul = "Kamu belum menulis pengumuman",
                pesan = "Pengumuman yang kamu terbitkan akan tercatat di sini.",
                modifier = modifier
            )

            else -> {
                LazyColumn(
                    modifier = modifier,
                    state = stateList,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp)
                ) {
                    item {
                        Text(
                            text = "${uiState.daftar.size} pengumuman diterbitkan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                        )
                    }
                    // Memakai ulang ItemView yang sama dengan DaftarPengumumanScreen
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