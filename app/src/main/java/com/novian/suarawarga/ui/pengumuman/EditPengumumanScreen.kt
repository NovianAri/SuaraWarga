package com.novian.suarawarga.ui.pengumuman

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun EditPengumumanScreen(
    id: Long,                              // Data yang DITERIMA dari DetailPengumumanScreen
    onBerhasil: (pesan: String) -> Unit,   // Mengirim hasil kembali ke DetailPengumumanScreen
    onBatal: () -> Unit,
    viewModel: PengumumanViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Ambil data lama untuk mengisi form
    LaunchedEffect(id) {
        if (uiState.terpilih?.id != id) viewModel.muatDetail(id)
    }

    LaunchedEffect(uiState.berhasilDisimpan) {
        if (uiState.berhasilDisimpan) {
            viewModel.resetStatus()
            onBerhasil("Pengumuman berhasil diperbarui")
        }
    }

    val dataLama = uiState.terpilih

    if (dataLama == null || dataLama.id != id) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        FormPengumuman(
            judulLayar = "Edit Pengumuman",
            teksTombol = "Simpan perubahan",
            sedangMenyimpan = uiState.sedangMenyimpan,
            pesanError = uiState.pesanError,
            onSimpan = { judul, isi, kategori, tanggal ->
                viewModel.simpan(id = id, judul, isi, kategori, tanggal) // id terisi = ubah
            },
            onBatal = onBatal,
            // Isi awal form = data lama
            judulAwal = dataLama.judul,
            isiAwal = dataLama.isi,
            kategoriAwal = dataLama.kategori,
            tanggalAwal = dataLama.tanggalKegiatan
        )
    }
}