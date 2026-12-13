package com.novian.suarawarga.navigasi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navArgument
import com.novian.suarawarga.ui.aduan.AduanViewModel
import com.novian.suarawarga.ui.aduan.DaftarAduanScreen
import com.novian.suarawarga.ui.aduan.DetailAduanScreen
import com.novian.suarawarga.ui.aduan.EditAduanScreen
import com.novian.suarawarga.ui.aduan.TambahAduanScreen
import com.novian.suarawarga.ui.autentikasi.AutentikasiViewModel
import com.novian.suarawarga.ui.autentikasi.LoginScreen
import com.novian.suarawarga.ui.autentikasi.RegisterScreen
import com.novian.suarawarga.ui.autentikasi.SplashScreen
import com.novian.suarawarga.ui.beranda.BerandaScreen
import com.novian.suarawarga.ui.pengumuman.DaftarPengumumanScreen
import com.novian.suarawarga.ui.aduan.AduanSayaScreen
import com.novian.suarawarga.ui.pengumuman.DetailPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.TambahPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.EditPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.PengumumanSayaScreen
import com.novian.suarawarga.ui.profil.ProfilScreen
import com.novian.suarawarga.ui.profil.EditProfilScreen

object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"
    const val TAMBAH_PENGUMUMAN = "pengumuman/tambah"
    const val DETAIL_PENGUMUMAN = "pengumuman/detail/{id}"   // {id} = argumen navigasi

    fun detailPengumuman(id: Long) = "pengumuman/detail/$id"

    const val EDIT_PENGUMUMAN = "pengumuman/edit/{id}"

    fun editPengumuman(id: Long) = "pengumuman/edit/$id"

    const val PENGUMUMAN_SAYA = "pengumuman/saya"


    const val EDIT_PROFIL = "profil/edit"

    // Fitur Aduan (Shevia)
    const val TAMBAH_ADUAN = "tambah_aduan"
    const val DETAIL_ADUAN = "detail_aduan/{id}"
    const val EDIT_ADUAN = "edit_aduan/{id}"
    fun detailAduan(id: Long) = "detail_aduan/$id"
    fun editAduan(id: Long) = "edit_aduan/$id"
    const val ADUAN_SAYA = "aduan_saya"
}

// Kunci untuk mengirim hasil antar screen lewat savedStateHandle
private const val KUNCI_EMAIL_TERDAFTAR = "email_terdaftar"
private const val KUNCI_PESAN_PENGUMUMAN = "pesan_pengumuman"
private const val KUNCI_PESAN_DETAIL = "pesan_detail"
private const val KUNCI_PESAN_PROFIL = "pesan_profil"

private const val KUNCI_PESAN_ADUAN = "pesan_aduan"

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    // Satu ViewModel dipakai bersama oleh semua screen Aduan
    val aduanViewModel: AduanViewModel = viewModel()

    NavHost(navController = navController, startDestination = Rute.SPLASH) {

        composable(Rute.SPLASH) {
            SplashScreen(
                onSudahLogin = {
                    navController.navigate(Rute.BERANDA) {
                        popUpTo(Rute.SPLASH) { inclusive = true }
                    }
                },
                onBelumLogin = {
                    navController.navigate(Rute.LOGIN) {
                        popUpTo(Rute.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(Rute.LOGIN) { entry ->
            val emailDariRegister by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_EMAIL_TERDAFTAR, null)
                .collectAsState()

            LoginScreen(
                emailDariRegister = emailDariRegister,
                onBerhasilLogin = {
                    navController.navigate(Rute.BERANDA) {
                        popUpTo(Rute.LOGIN) { inclusive = true }
                    }
                },
                onKeRegister = { navController.navigate(Rute.REGISTER) }
            )
        }

        composable(Rute.REGISTER) {
            RegisterScreen(
                onBerhasilRegister = { email ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_EMAIL_TERDAFTAR, email)
                    navController.popBackStack()
                },
                onKeLogin = { navController.popBackStack() }
            )
        }

        composable(Rute.BERANDA) { entry ->
            val pesanPengumuman by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_PENGUMUMAN, null)
                .collectAsState()

            val pesanProfil by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_PROFIL, null)
                .collectAsState()

            val pesanAduan by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_ADUAN, null)
                .collectAsState()

            BerandaScreen(
                kontenAduan = { modifier ->
                    // Daftar Aduan (Shevia), tampil sebagai tab di Beranda
                    Box(modifier = modifier) {
                        DaftarAduanScreen(
                            viewModel = aduanViewModel,
                            onTambahAduan = { navController.navigate(Rute.TAMBAH_ADUAN) },
                            onAduanDipilih = { id -> navController.navigate(Rute.detailAduan(id)) },
                            onAduanSaya = { navController.navigate(Rute.ADUAN_SAYA) },
                            pesanHasil = pesanAduan,
                            onPesanDitampilkan = { entry.savedStateHandle[KUNCI_PESAN_ADUAN] = null }
                        )
                    }
                },
                kontenPengumuman = { modifier ->
                    DaftarPengumumanScreen(
                        modifier = modifier,
                        pesanHasil = pesanPengumuman,
                        onPesanDitampilkan = {
                            entry.savedStateHandle[KUNCI_PESAN_PENGUMUMAN] = null
                        },
                        onBukaDetail = { id ->
                            // MENGIRIM id ke DetailPengumumanScreen
                            navController.navigate(Rute.detailPengumuman(id))
                        },
                        onTambah = { navController.navigate(Rute.TAMBAH_PENGUMUMAN) },
                        onKePengumumanSaya = { navController.navigate(Rute.PENGUMUMAN_SAYA) }
                    )
                },
                kontenProfil = { modifier ->
                    ProfilScreen(
                        modifier = modifier,
                        pesanHasil = pesanProfil,
                        onPesanDitampilkan = {
                            entry.savedStateHandle[KUNCI_PESAN_PROFIL] = null
                        },
                        onEditProfil = { navController.navigate(Rute.EDIT_PROFIL) },
                        onLogout = {
                            navController.navigate(Rute.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    )
                }
            )
        }

        // ---------- Fitur Aduan (Shevia) ----------
        composable(Rute.TAMBAH_ADUAN) {
            TambahAduanScreen(
                viewModel = aduanViewModel,
                onSelesai = { pesan ->
                    // MENGIRIM hasil ke Beranda (tab Aduan), lalu kembali
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_PESAN_ADUAN, pesan)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rute.DETAIL_ADUAN,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            // MENERIMA id yang dikirim dari layar daftar
            val id = entry.arguments?.getLong("id") ?: 0L
            DetailAduanScreen(
                id = id,
                viewModel = aduanViewModel,
                onKembali = { navController.popBackStack() },
                onEdit = { navController.navigate(Rute.editAduan(it)) }
            )
        }

        composable(Rute.TAMBAH_PENGUMUMAN) {
            TambahPengumumanScreen(
                onBerhasil = { pesan ->
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_PESAN_PENGUMUMAN, pesan)
                    navController.popBackStack()
                },
                onBatal = { navController.popBackStack() }
            )
        }

        composable(
            route = Rute.DETAIL_PENGUMUMAN,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            // MENERIMA id dari DaftarPengumumanScreen
            val id = entry.arguments?.getLong("id") ?: 0L
            val pesanDariEdit by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_DETAIL, null)
                .collectAsState()

            DetailPengumumanScreen(
                id = id,
                pesanHasil = pesanDariEdit,
                onPesanDitampilkan = { entry.savedStateHandle[KUNCI_PESAN_DETAIL] = null },
                onKembali = { navController.popBackStack() },
                onEdit = { idPengumuman ->
                    navController.navigate(Rute.editPengumuman(idPengumuman))
                },
                onBerhasilDihapus = { pesan ->
                    // Detail bisa dibuka dari Daftar ATAU dari Pengumuman Saya,
                    // jadi Beranda selalu diberi tahu agar daftarnya dimuat ulang
                    navController.getBackStackEntry(Rute.BERANDA)
                        .savedStateHandle[KUNCI_PESAN_PENGUMUMAN] = pesan
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Rute.EDIT_ADUAN,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            EditAduanScreen(
                id = id,
                viewModel = aduanViewModel,
                onKembali = { navController.popBackStack() },
                onSelesai = { navController.popBackStack() }
            )
        }

        composable(Rute.ADUAN_SAYA) {
            AduanSayaScreen(
                viewModel = aduanViewModel,
                onKembali = { navController.popBackStack() },
                onAduanDipilih = { id -> navController.navigate(Rute.detailAduan(id)) }
            )
        }
        composable(
            route = Rute.EDIT_PENGUMUMAN,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L

            EditPengumumanScreen(
                id = id,
                onBerhasil = { pesan ->
                    // MENGIRIM hasil ke DetailPengumumanScreen
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_PESAN_DETAIL, pesan)
                    // Beri tahu juga daftar di Beranda agar dimuat ulang saat pengguna kembali
                    navController.getBackStackEntry(Rute.BERANDA)
                        .savedStateHandle[KUNCI_PESAN_PENGUMUMAN] = pesan
                    navController.popBackStack()
                },
                onBatal = { navController.popBackStack() }
            )
        }

        composable(Rute.PENGUMUMAN_SAYA) {
            PengumumanSayaScreen(
                onKembali = { navController.popBackStack() },
                onBukaDetail = { id -> navController.navigate(Rute.detailPengumuman(id)) }
            )
        }

        composable(Rute.EDIT_PROFIL) {
            EditProfilScreen(
                onBerhasil = { pesan ->
                    // MENGIRIM hasil ke ProfilScreen (tab di dalam Beranda)
                    navController.getBackStackEntry(Rute.BERANDA)
                        .savedStateHandle[KUNCI_PESAN_PROFIL] = pesan
                    navController.popBackStack()
                },
                onBatal = { navController.popBackStack() }
            )
        }
    }
}

// SEMENTARA: diganti DaftarAduanScreen
@Composable
private fun KontenSementara(teks: String, modifier: Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = teks, textAlign = TextAlign.Center)
    }
}

// SEMENTARA: diganti ProfilScreen
@Composable
private fun ProfilSementara(
    modifier: Modifier,
    onLogout: () -> Unit,
    viewModel: AutentikasiViewModel = viewModel()
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Profil (langkah berikutnya)")
        Button(onClick = { viewModel.logout(onSelesai = onLogout) }) {
            Text("Keluar")
        }
    }
}