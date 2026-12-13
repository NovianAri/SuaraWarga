package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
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
        topBar = {
            TopAppBar(
                title = { Text("Pengumuman Saya") },
                navigationIcon = { TextButton(onClick = onKembali) { Text("Kembali") } }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            when {
                uiState.sedangMemuat && uiState.daftar.isEmpty() -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.pesanError != null && uiState.daftar.isEmpty() -> {
                    Text(
                        text = uiState.pesanError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                uiState.daftar.isEmpty() -> {
                    Text(
                        text = "Kamu belum membuat pengumuman",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                else -> {
                    LazyColumn(
                        state = stateList,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Text(
                                text = "${uiState.daftar.size} pengumuman diterbitkan",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                        items(uiState.daftar, key = { it.id }) { pengumuman ->
                            // Memakai ulang ItemView yang sama dengan DaftarPengumumanScreen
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