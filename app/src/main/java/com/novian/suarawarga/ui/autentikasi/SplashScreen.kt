package com.novian.suarawarga.ui.autentikasi

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.ui.komponen.Ikon
import dev.vicart.compose.material.symbols.MaterialSymbols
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            LogoSuaraWarga(ukuranIkon = 32.dp, ukuranKotak = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text("SuaraWarga", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(24.dp))
            LinearProgressIndicator(
                modifier = Modifier.width(48.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
            )
        }
    }
}

// Logo: kotak espresso bersudut kecil berisi ikon megafon
@Composable
fun LogoSuaraWarga(ukuranIkon: Dp = 22.dp, ukuranKotak: Dp = 40.dp) {
    Box(
        modifier = Modifier
            .size(ukuranKotak)
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Ikon(
            ikon = MaterialSymbols.CAMPAIGN,
            terisi = true,
            ukuran = ukuranIkon,
            warna = MaterialTheme.colorScheme.onPrimary
        )
    }
}

// Logo kecil + nama aplikasi, untuk bagian atas Login & Register
@Composable
fun MerekSuaraWarga() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        LogoSuaraWarga()
        Text("SuaraWarga", style = MaterialTheme.typography.titleMedium)
    }
}