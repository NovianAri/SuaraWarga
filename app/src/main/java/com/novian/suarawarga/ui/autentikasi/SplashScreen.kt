package com.novian.suarawarga.ui.autentikasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun SplashScreen(
    onSudahLogin: () -> Unit,
    onBelumLogin: () -> Unit,
    viewModel: AutentikasiViewModel = viewModel()
) {
    val status by viewModel.statusSesi.collectAsState()

    // Setiap kali status sesi berubah, tentukan tujuan berikutnya
    LaunchedEffect(status) {
        when (status) {
            is SessionStatus.Authenticated -> onSudahLogin()
            is SessionStatus.NotAuthenticated,
            is SessionStatus.RefreshFailure -> onBelumLogin()
            else -> Unit // Initializing: tunggu Supabase memuat sesi tersimpan
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "SuaraWarga",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            CircularProgressIndicator()
        }
    }
}