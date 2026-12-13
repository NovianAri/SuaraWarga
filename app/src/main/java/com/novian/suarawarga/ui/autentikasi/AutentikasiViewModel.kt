package com.novian.suarawarga.ui.autentikasi

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novian.suarawarga.data.remote.Supabase
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import io.github.jan.supabase.auth.status.SessionStatus

// State yang diamati oleh LoginScreen & RegisterScreen
data class AutentikasiUiState(
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    val berhasilLogin: Boolean = false,
    val berhasilRegister: Boolean = false
)

class AutentikasiViewModel : ViewModel() {

    private val auth = Supabase.client.auth

    // _uiState hanya bisa diubah di dalam ViewModel; UI hanya membaca uiState
    private val _uiState = MutableStateFlow(AutentikasiUiState())
    val uiState: StateFlow<AutentikasiUiState> = _uiState.asStateFlow()
    // Status sesi dari Supabase: Initializing, Authenticated, NotAuthenticated, dll.
    val statusSesi: StateFlow<SessionStatus> = auth.sessionStatus

    fun logout(onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                auth.signOut()
            } catch (_: Exception) {
                // Tetap keluar dari aplikasi meskipun request gagal
            }
            onSelesai()
        }
    }

    fun login(email: String, kataSandi: String) {
        if (email.isBlank() || kataSandi.isBlank()) {
            _uiState.update { it.copy(pesanError = "Email dan kata sandi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                auth.signInWith(Email) {
                    this.email = email.trim()
                    password = kataSandi
                }
                _uiState.update { it.copy(sedangMemuat = false, berhasilLogin = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun register(namaLengkap: String, email: String, kataSandi: String) {
        when {
            namaLengkap.isBlank() || email.isBlank() || kataSandi.isBlank() -> {
                _uiState.update { it.copy(pesanError = "Semua kolom wajib diisi") }
                return
            }
            kataSandi.length < 6 -> {
                _uiState.update { it.copy(pesanError = "Kata sandi minimal 6 karakter") }
                return
            }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                auth.signUpWith(Email) {
                    this.email = email.trim()
                    password = kataSandi
                    // Dibaca oleh trigger buat_profil_baru() di Supabase
                    data = buildJsonObject { put("nama_lengkap", namaLengkap.trim()) }
                }
                // Keluar lagi agar pengguna login manual dari LoginScreen
                auth.signOut()
                _uiState.update { it.copy(sedangMemuat = false, berhasilRegister = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    // Dipanggil setelah UI selesai menangani "berhasil" agar tidak terpicu dua kali
    fun resetStatus() {
        _uiState.value = AutentikasiUiState()
    }

    private fun pesanRamah(e: Exception): String {
        val pesan = e.message.orEmpty()
        return when {
            pesan.contains("Invalid login credentials", true) -> "Email atau kata sandi salah"
            pesan.contains("already registered", true) -> "Email sudah terdaftar"
            pesan.contains("Unable to resolve host", true) -> "Tidak ada koneksi internet"
            else -> "Terjadi kesalahan: ${pesan.lineSequence().firstOrNull().orEmpty()}"
        }
    }
}