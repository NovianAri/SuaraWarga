package com.novian.suarawarga.ui.autentikasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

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
    var tampilkanSandi by rememberSaveable { mutableStateOf(false) }

    // Saat login berhasil: reset status lalu pindah ke Beranda
    LaunchedEffect(uiState.berhasilLogin) {
        if (uiState.berhasilLogin) {
            viewModel.resetStatus()
            onBerhasilLogin()
        }
    }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(48.dp))
            Text(
                text = "SuaraWarga",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Sampaikan aduan, wujudkan lingkungan yang lebih baik",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(24.dp))

            if (emailDariRegister != null) {
                Text(
                    text = "Pendaftaran berhasil! Silakan masuk.",
                    color = MaterialTheme.colorScheme.primary
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = kataSandi,
                onValueChange = { kataSandi = it },
                label = { Text("Kata sandi") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                visualTransformation = if (tampilkanSandi) VisualTransformation.None
                else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { tampilkanSandi = !tampilkanSandi }) {
                        Text(if (tampilkanSandi) "Sembunyikan" else "Tampilkan")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            uiState.pesanError?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.login(email, kataSandi) },
                enabled = !uiState.sedangMemuat,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (uiState.sedangMemuat) {
                    CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Text("Masuk")
                }
            }

            TextButton(onClick = onKeRegister) {
                Text("Belum punya akun? Daftar")
            }
        }
    }
}