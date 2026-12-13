package com.novian.suarawarga.ui.autentikasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.ui.komponen.TombolIkon
import com.novian.suarawarga.ui.komponen.TombolUtama
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun RegisterScreen(
    onBerhasilRegister: (email: String) -> Unit,  // Mengirim email kembali ke LoginScreen
    onKeLogin: () -> Unit,
    viewModel: AutentikasiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var namaLengkap by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var kataSandi by rememberSaveable { mutableStateOf("") }

    // Saat register berhasil: kirim email ke LoginScreen
    LaunchedEffect(uiState.berhasilRegister) {
        if (uiState.berhasilRegister) {
            viewModel.resetStatus()
            onBerhasilRegister(email.trim())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Panah kembali ke halaman Login
        TombolIkon(ikon = MaterialSymbols.ARROW_BACK, deskripsi = "Kembali ke halaman masuk", onKlik = onKeLogin)
        Spacer(Modifier.height(8.dp))

        Text("Buat akun warga", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Cukup nama, email, dan kata sandi. Tidak sampai satu menit.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = namaLengkap,
            onValueChange = { namaLengkap = it },
            label = { Text("Nama lengkap") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        KolomKataSandi(nilai = kataSandi, onUbah = { kataSandi = it }, label = "Kata sandi (min. 6 karakter)")

        uiState.pesanError?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        TombolUtama(
            teks = "Daftar",
            onKlik = { viewModel.register(namaLengkap, email, kataSandi) },
            memuat = uiState.sedangMemuat,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Sudah punya akun?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onKeLogin) { Text("Masuk") }
        }
    }
}