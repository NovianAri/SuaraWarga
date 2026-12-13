package com.novian.suarawarga.ui.aduan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp

@Composable
fun AduanSayaScreen(
    viewModel: AduanViewModel,
    onKembali: () -> Unit,
    onAduanDipilih: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // Ambil aduan milik sendiri setiap kali layar ini dibuka
    LaunchedEffect(Unit) { viewModel.ambilAduanSaya() }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            TextButton(onClick = onKembali, modifier = Modifier.padding(horizontal = 8.dp)) {
                Text("Kembali")
            }
            Text(
                text = "Aduan Saya",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.sedangMemuat && uiState.aduanSaya.isEmpty() ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center))

                    uiState.pesanError != null && uiState.aduanSaya.isEmpty() ->
                        Column(
                            modifier = Modifier.align(Alignment.Center).padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(uiState.pesanError.orEmpty(), color = MaterialTheme.colorScheme.error)
                            Button(onClick = viewModel::ambilAduanSaya) { Text("Coba lagi") }
                        }

                    uiState.aduanSaya.isEmpty() ->
                        Text("Kamu belum membuat aduan", Modifier.align(Alignment.Center))

                    else -> LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(uiState.aduanSaya, key = { it.id }) { aduan ->
                            AduanItem(aduan = aduan, onClick = { onAduanDipilih(aduan.id) })
                        }
                    }
                }
            }
        }
    }
}