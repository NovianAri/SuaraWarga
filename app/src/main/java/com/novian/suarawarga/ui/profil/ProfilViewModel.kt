package com.novian.suarawarga.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novian.suarawarga.data.model.Profil
import com.novian.suarawarga.data.repository.ProfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfilUiState(
    val profil: Profil? = null,
    val email: String? = null,
    val sedangMemuat: Boolean = false,
    val sedangMenyimpan: Boolean = false,
    val pesanError: String? = null,
    val berhasilDisimpan: Boolean = false
)

class ProfilViewModel(
    private val repository: ProfilRepository = ProfilRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilUiState())
    val uiState: StateFlow<ProfilUiState> = _uiState.asStateFlow()

    private var sudahDimuat = false

    // Sama seperti Pengumuman: tidak memuat ulang saat layar dirotasi
    fun muatAwal() {
        if (sudahDimuat) return
        sudahDimuat = true
        muatProfil()
    }

    fun muatProfil() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val profil = repository.ambilProfilSaya()
                _uiState.update {
                    it.copy(
                        profil = profil,
                        email = repository.emailSaatIni(),
                        sedangMemuat = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    // Menyimpan perubahan dari EditProfilScreen.
    // fotoBaru == null berarti foto tidak diganti.
    fun simpan(namaBaru: String, fotoBaru: ByteArray?) {
        if (namaBaru.isBlank()) {
            _uiState.update { it.copy(pesanError = "Nama tidak boleh kosong") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                // 1. Upload foto ke Cloud Storage (jika ada foto baru)
                if (fotoBaru != null) {
                    repository.unggahFotoProfil(fotoBaru)
                }
                // 2. Ubah nama (jika berbeda dari sebelumnya)
                if (namaBaru.trim() != _uiState.value.profil?.namaLengkap) {
                    repository.ubahNama(namaBaru.trim())
                }
                _uiState.update { it.copy(sedangMenyimpan = false, berhasilDisimpan = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun resetStatus() {
        _uiState.update { it.copy(berhasilDisimpan = false, pesanError = null) }
    }

    private fun pesanRamah(e: Exception): String {
        val pesan = e.message.orEmpty()
        return when {
            pesan.contains("Unable to resolve host", true) -> "Tidak ada koneksi internet"
            pesan.contains("row-level security", true) -> "Upload ditolak oleh aturan keamanan"
            pesan.contains("Payload too large", true) -> "Ukuran foto terlalu besar"
            else -> "Terjadi kesalahan: ${pesan.lineSequence().firstOrNull().orEmpty()}"
        }
    }
}