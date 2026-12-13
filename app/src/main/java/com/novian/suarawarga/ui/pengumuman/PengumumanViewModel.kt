package com.novian.suarawarga.ui.pengumuman

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novian.suarawarga.data.model.Pengumuman
import com.novian.suarawarga.data.model.PengumumanInput
import com.novian.suarawarga.data.repository.PengumumanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

val DAFTAR_KATEGORI_PENGUMUMAN = listOf("Kegiatan", "Layanan", "Informasi", "Darurat")

data class PengumumanUiState(
    // Daftar (DaftarPengumumanScreen & PengumumanSayaScreen)
    val daftar: List<Pengumuman> = emptyList(),
    val kategoriTerpilih: String? = null, // null = semua kategori
    val sedangMemuat: Boolean = false,
    val pesanError: String? = null,
    // Detail (DetailPengumumanScreen & EditPengumumanScreen)
    val terpilih: Pengumuman? = null,
    // Form (TambahPengumumanScreen & EditPengumumanScreen)
    val sedangMenyimpan: Boolean = false,
    val berhasilDisimpan: Boolean = false,
    val berhasilDihapus: Boolean = false
)

class PengumumanViewModel(
    private val repository: PengumumanRepository = PengumumanRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PengumumanUiState())
    val uiState: StateFlow<PengumumanUiState> = _uiState.asStateFlow()

    private var sudahDimuat = false

    // Dipanggil saat screen pertama kali tampil. Saat layar dirotasi, ViewModel
    // tetap hidup sehingga data tidak diambil ulang dan tidak hilang.
    fun muatAwal() {
        if (sudahDimuat) return
        sudahDimuat = true
        muatDaftar()
    }

    fun muatDaftar() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val hasil = repository.ambilSemua(_uiState.value.kategoriTerpilih)
                _uiState.update { it.copy(daftar = hasil, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun pilihKategori(kategori: String?) {
        _uiState.update { it.copy(kategoriTerpilih = kategori) }
        muatDaftar()
    }

    fun muatMilikSaya() {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val hasil = repository.ambilMilikSaya()
                _uiState.update { it.copy(daftar = hasil, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    fun muatDetail(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMemuat = true, pesanError = null) }
            try {
                val hasil = repository.ambilById(id)
                _uiState.update { it.copy(terpilih = hasil, sedangMemuat = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMemuat = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    // id == null → tambah baru (C); id != null → ubah (U)
    fun simpan(id: Long?, judul: String, isi: String, kategori: String, tanggalKegiatan: String?) {
        if (judul.isBlank() || isi.isBlank()) {
            _uiState.update { it.copy(pesanError = "Judul dan isi wajib diisi") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                val input = PengumumanInput(judul.trim(), isi.trim(), kategori, tanggalKegiatan)
                if (id == null) repository.tambah(input) else repository.ubah(id, input)
                _uiState.update { it.copy(sedangMenyimpan = false, berhasilDisimpan = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    // D
    fun hapus(id: Long) {
        viewModelScope.launch {
            _uiState.update { it.copy(sedangMenyimpan = true, pesanError = null) }
            try {
                repository.hapus(id)
                _uiState.update { it.copy(sedangMenyimpan = false, berhasilDihapus = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(sedangMenyimpan = false, pesanError = pesanRamah(e)) }
            }
        }
    }

    // Hanya pembuat yang boleh melihat tombol Edit & Hapus
    fun adalahMilikSaya(pengumuman: Pengumuman): Boolean =
        pengumuman.penggunaId == repository.idPenggunaSaatIni()

    fun resetStatus() {
        _uiState.update { it.copy(berhasilDisimpan = false, berhasilDihapus = false, pesanError = null) }
    }

    private fun pesanRamah(e: Exception): String {
        val pesan = e.message.orEmpty()
        return when {
            pesan.contains("Unable to resolve host", true) -> "Tidak ada koneksi internet"
            pesan.contains("permission denied", true) -> "Akses ditolak. Coba login ulang."
            else -> "Terjadi kesalahan: ${pesan.lineSequence().firstOrNull().orEmpty()}"
        }
    }
}