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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.novian.suarawarga.ui.komponen.InfoKecil
import com.novian.suarawarga.ui.komponen.KartuSuara
import com.novian.suarawarga.ui.komponen.TombolIkon
import com.novian.suarawarga.ui.komponen.TombolUtama
import dev.vicart.compose.material.symbols.MaterialSymbols

@Composable
fun LoginScreen(
    emailDariRegister: String?,      // Data yang dikirim balik dari RegisterScreen
    onBerhasilLogin: () -> Unit,
    onKeRegister: () -> Unit,
    viewModel: AutentikasiViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // rememberSaveable: isian tetap ada saat layar dirotasi
    var email by rememberSaveable(emailDariRegister) { mutableStateOf(emailDariRegister.orEmpty()) }
    var kataSandi by rememberSaveable { mutableStateOf("") }

    // Saat login berhasil: reset status lalu pindah ke Beranda
    LaunchedEffect(uiState.berhasilLogin) {
        if (uiState.berhasilLogin) {
            viewModel.resetStatus()
            onBerhasilLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MerekSuaraWarga()
        Spacer(Modifier.height(32.dp))

        Text("Masuk ke akunmu", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Sampaikan aduan dan ikuti kabar terbaru dari kelurahan.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        // Hasil dari RegisterScreen ditampilkan sebagai kotak konfirmasi
        if (emailDariRegister != null) {
            KartuSuara {
                InfoKecil(ikon = MaterialSymbols.CHECK_CIRCLE, teks = "Pendaftaran berhasil")
                Text("Silakan masuk dengan akun barumu.", style = MaterialTheme.typography.bodyMedium)
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )

        KolomKataSandi(nilai = kataSandi, onUbah = { kataSandi = it })

        uiState.pesanError?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }

        TombolUtama(
            teks = "Masuk",
            onKlik = { viewModel.login(email, kataSandi) },
            memuat = uiState.sedangMemuat,
            modifier = Modifier.fillMaxWidth()
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Belum punya akun?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onKeRegister) { Text("Daftar") }
        }
    }
}

// Kolom kata sandi dengan ikon mata untuk menampilkan/menyembunyikan isinya.
// Dipakai di Login & Register.
@Composable
fun KolomKataSandi(
    nilai: String,
    onUbah: (String) -> Unit,
    label: String = "Kata sandi"
) {
    var tampilkan by rememberSaveable { mutableStateOf(false) }
    OutlinedTextField(
        value = nilai,
        onValueChange = onUbah,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (tampilkan) VisualTransformation.None else PasswordVisualTransformation(),
        trailingIcon = {
            TombolIkon(
                ikon = if (tampilkan) MaterialSymbols.VISIBILITY_OFF else MaterialSymbols.VISIBILITY,
                deskripsi = if (tampilkan) "Sembunyikan kata sandi" else "Tampilkan kata sandi",
                warna = MaterialTheme.colorScheme.onSurfaceVariant,
                onKlik = { tampilkan = !tampilkan }
            )
        },
        modifier = Modifier.fillMaxWidth()
    )
}