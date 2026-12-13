package com.novian.suarawarga.ui.aduan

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
import com.novian.suarawarga.ui.komponen.BarAtas
import com.novian.suarawarga.ui.komponen.TampilanError
import com.novian.suarawarga.ui.komponen.TampilanKosong
import com.novian.suarawarga.ui.komponen.TampilanMemuat
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun AduanSayaScreen(
    viewModel: AduanViewModel,
    onKembali: () -> Unit,
    onAduanDipilih: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val stateList = rememberLazyListState()

    // Ambil aduan milik sendiri setiap kali layar ini dibuka
    LaunchedEffect(Unit) { viewModel.ambilAduanSaya() }

    Scaffold(
        topBar = { BarAtas(judul = "Aduan saya", onKiri = onKembali) }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when {
            uiState.sedangMemuat && uiState.aduanSaya.isEmpty() -> TampilanMemuat(modifier)

            uiState.pesanError != null && uiState.aduanSaya.isEmpty() -> TampilanError(
                pesan = uiState.pesanError.orEmpty(),
                onCobaLagi = viewModel::ambilAduanSaya,
                modifier = modifier
            )

            uiState.aduanSaya.isEmpty() -> TampilanKosong(
                ikon = MaterialSymbols.INBOX,
                judul = "Kamu belum membuat aduan",
                pesan = "Aduan yang kamu laporkan beserta statusnya akan tercatat di sini.",
                modifier = modifier
            )

            else -> LazyColumn(
                modifier = modifier,
                state = stateList,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp)
            ) {
                item {
                    Text(
                        text = "${uiState.aduanSaya.size} aduan dilaporkan",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                    )
                }
                itemsIndexed(uiState.aduanSaya, key = { _, item -> item.id }) { indeks, aduan ->
                    AduanItem(
                        aduan = aduan,
                        onClick = { onAduanDipilih(aduan.id) },
                        indeks = indeks,
                        jumlah = uiState.aduanSaya.size
                    )
                }
            }
        }
    }
}