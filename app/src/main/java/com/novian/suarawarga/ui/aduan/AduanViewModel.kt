package com.novian.suarawarga.ui.aduan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.novian.suarawarga.data.model.Aduan
import com.novian.suarawarga.data.model.AduanBaru
import com.novian.suarawarga.data.remote.unggahFoto
import com.novian.suarawarga.data.repository.AduanRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// State yang diamati oleh semua screen Aduan
data class AduanUiState(
    val sedangMemuat: Boolean = false,
    val sedangMengirim: Boolean = false,
    val daftarAduan: List<Aduan> = emptyList(),
    val kategoriDipilih: String? = null,   // null berarti Semua
    val pesanError: String? = null,
    val berhasilTambah: Boolean = false,
    val aduanTerpilih: Aduan? = null,
    val sedangMemuatDetail: Boolean = false,
    val idPengguna: String? = null,
    val berhasilUbah: Boolean = false,
    val aduanSaya: List<Aduan> = emptyList()
)

class AduanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AduanRepository()

    private val _uiState = MutableStateFlow(AduanUiState(idPengguna = repository.idPenggunaSaya()))
    val uiState: StateFlow<AduanUiState> = _uiState.asStateFlow()

    fun ambilDaftarAduan() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val hasil = repository.ambilDaftarAduan(_uiState.value.kategoriDipilih)
                _uiState.update { it.copy(sedangMemuat = false, daftarAduan = hasil) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun pilihKategori(kategori: String?) {
        _uiState.update { it.copy(kategoriDipilih = kategori) }
        ambilDaftarAduan()
    }

    fun ambilDetailAduan(id: Long) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    sedangMemuatDetail = true,
                    aduanTerpilih = null,
                    pesanError = null,
                    idPengguna = repository.idPenggunaSaya()
                )
            }
            try {
                val hasil = repository.ambilAduan(id)
                _uiState.update { it.copy(sedangMemuatDetail = false, aduanTerpilih = hasil) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuatDetail = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun ambilAduanSaya() {
        viewModelScope.launch {
            val idSaya = repository.idPenggunaSaya()
            if (idSaya == null) {
                _uiState.update { it.copy(pesanError = "Sesi login tidak ditemukan, silakan masuk lagi") }
                return@launch
            }
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null, idPengguna = idSaya) }
            try {
                val hasil = repository.ambilAduanSaya(idSaya)
                _uiState.update { it.copy(sedangMemuat = false, aduanSaya = hasil) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun tambahAduan(
        judul: String,
        deskripsi: String,
        kategori: String,
        lokasi: String,
        uriFoto: Uri?
    ) {
        if (judul.isBlank() || deskripsi.isBlank() || kategori.isBlank() || lokasi.isBlank()) {
            _uiState.update { it.copy(pesanError = "Judul, deskripsi, kategori, dan lokasi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesanError = null) }
            try {
                // Foto bersifat opsional. Kalau ada, unggah dulu lalu simpan URL-nya
                val urlFoto = uriFoto?.let {
                    unggahFoto("foto-aduan", bacaBytes(it), ekstensiDari(it))
                }
                repository.tambahAduan(
                    AduanBaru(judul.trim(), deskripsi.trim(), kategori, lokasi.trim(), urlFoto)
                )
                _uiState.update { it.copy(sedangMengirim = false, berhasilTambah = true) }
                ambilDaftarAduan()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun ubahAduan(
        id: Long,
        judul: String,
        deskripsi: String,
        kategori: String,
        lokasi: String,
        status: String
    ) {
        if (judul.isBlank() || deskripsi.isBlank() || kategori.isBlank() || lokasi.isBlank()) {
            _uiState.update { it.copy(pesanError = "Judul, deskripsi, kategori, dan lokasi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMengirim = true, pesanError = null) }
            try {
                repository.ubahAduan(id, judul.trim(), deskripsi.trim(), kategori, lokasi.trim(), status)
                _uiState.update { it.copy(sedangMengirim = false, berhasilUbah = true) }
                ambilDaftarAduan()
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMengirim = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun hapusAduan(id: Long, onSelesai: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.hapusAduan(id)
                ambilDaftarAduan()
                onSelesai()
            } catch (e: Exception) {
                _uiState.update { it.copy(pesanError = pesanRamah(e)) }
                _uiState.update { it.copy(aduanTerpilih = null) }
            }
        }
    }

    // Dipanggil setelah UI selesai menangani status berhasil agar tidak terpicu dua kali
    fun resetStatus() {
        _uiState.update { it.copy(berhasilTambah = false, berhasilUbah = false, pesanError = null) }
    }

    private suspend fun bacaBytes(uri: Uri): ByteArray = withContext(Dispatchers.IO) {
        getApplication<Application>().contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Foto tidak bisa dibaca")
    }

    private fun ekstensiDari(uri: Uri): String =
        when (getApplication<Application>().contentResolver.getType(uri)) {
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> "jpg"
        }

    private fun pesanRamah(e: Exception): String {
        val pesan = e.message.orEmpty()
        return when {
            pesan.contains("Unable to resolve host", true) -> "Tidak ada koneksi internet"
            pesan.contains("row-level security", true) -> "Ditolak oleh aturan akses (RLS) Supabase"
            pesan.contains("permission denied", true) -> "Akses ke tabel ditolak, cek izin di Supabase"
            else -> "Terjadi kesalahan: ${pesan.lineSequence().firstOrNull().orEmpty()}"
        }
    }
}