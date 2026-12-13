package com.novian.suarawarga.navigasi

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.novian.suarawarga.ui.aduan.AduanSayaScreen
import com.novian.suarawarga.ui.aduan.AduanViewModel
import com.novian.suarawarga.ui.aduan.DaftarAduanScreen
import com.novian.suarawarga.ui.aduan.DetailAduanScreen
import com.novian.suarawarga.ui.aduan.EditAduanScreen
import com.novian.suarawarga.ui.aduan.TambahAduanScreen
import com.novian.suarawarga.ui.autentikasi.LoginScreen
import com.novian.suarawarga.ui.autentikasi.RegisterScreen
import com.novian.suarawarga.ui.autentikasi.SplashScreen
import com.novian.suarawarga.ui.beranda.BerandaScreen
import com.novian.suarawarga.ui.pengumuman.DaftarPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.DetailPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.EditPengumumanScreen
import com.novian.suarawarga.ui.pengumuman.PengumumanSayaScreen
import com.novian.suarawarga.ui.pengumuman.TambahPengumumanScreen
import com.novian.suarawarga.ui.profil.EditProfilScreen
import com.novian.suarawarga.ui.profil.ProfilScreen

// Daftar alamat (route) setiap screen. {id} adalah argumen navigasi.
object Rute {
    // Autentikasi & Beranda
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"

    // Fitur Aduan
    const val TAMBAH_ADUAN = "aduan/tambah"
    const val DETAIL_ADUAN = "aduan/detail/{id}"
    const val EDIT_ADUAN = "aduan/edit/{id}"
    const val ADUAN_SAYA = "aduan/saya"
    fun detailAduan(id: Long) = "aduan/detail/$id"
    fun editAduan(id: Long) = "aduan/edit/$id"

    // Fitur Pengumuman
    const val TAMBAH_PENGUMUMAN = "pengumuman/tambah"
    const val DETAIL_PENGUMUMAN = "pengumuman/detail/{id}"
    const val EDIT_PENGUMUMAN = "pengumuman/edit/{id}"
    const val PENGUMUMAN_SAYA = "pengumuman/saya"
    fun detailPengumuman(id: Long) = "pengumuman/detail/$id"
    fun editPengumuman(id: Long) = "pengumuman/edit/$id"

    // Fitur Profil
    const val EDIT_PROFIL = "profil/edit"
}

// Kunci untuk mengirim hasil antar screen lewat savedStateHandle
private const val KUNCI_EMAIL_TERDAFTAR = "email_terdaftar"
private const val KUNCI_PESAN_ADUAN = "pesan_aduan"
private const val KUNCI_PESAN_PENGUMUMAN = "pesan_pengumuman"
private const val KUNCI_PESAN_DETAIL = "pesan_detail"
private const val KUNCI_PESAN_PROFIL = "pesan_profil"

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
    // Satu ViewModel dipakai bersama oleh semua screen Aduan
    val aduanViewModel: AduanViewModel = viewModel()

    NavHost(navController = navController, startDestination = Rute.SPLASH) {

        // ==================== AUTENTIKASI ====================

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
            // MENERIMA email yang dikirim balik oleh RegisterScreen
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
                    // MENGIRIM email ke LoginScreen, lalu kembali
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_EMAIL_TERDAFTAR, email)
                    navController.popBackStack()
                },
                onKeLogin = { navController.popBackStack() }
            )
        }

        // ==================== BERANDA (3 TAB) ====================

        composable(Rute.BERANDA) { entry ->
            // MENERIMA hasil dari screen lain untuk setiap tab
            val pesanAduan by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_ADUAN, null)
                .collectAsState()
            val pesanPengumuman by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_PENGUMUMAN, null)
                .collectAsState()
            val pesanProfil by entry.savedStateHandle
                .getStateFlow<String?>(KUNCI_PESAN_PROFIL, null)
                .collectAsState()

            BerandaScreen(
                kontenAduan = { modifier ->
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
                        onBukaDetail = { id -> navController.navigate(Rute.detailPengumuman(id)) },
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

        // ==================== FITUR ADUAN ====================

        composable(Rute.TAMBAH_ADUAN) {
            TambahAduanScreen(
                viewModel = aduanViewModel,
                onSelesai = { pesan ->
                    // MENGIRIM hasil ke Beranda (tab Aduan), lalu kembali
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_PESAN_ADUAN, pesan)
                    navController.popBackStack()
                },
                onBatal = { navController.popBackStack() }
            )
        }

        composable(
            route = Rute.DETAIL_ADUAN,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            // MENERIMA id yang dikirim dari Daftar Aduan / Aduan Saya
            val id = entry.arguments?.getLong("id") ?: 0L
            DetailAduanScreen(
                id = id,
                viewModel = aduanViewModel,
                onKembali = { navController.popBackStack() },
                onEdit = { idAduan -> navController.navigate(Rute.editAduan(idAduan)) }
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

        // ==================== FITUR PENGUMUMAN ====================

        composable(Rute.TAMBAH_PENGUMUMAN) {
            TambahPengumumanScreen(
                onBerhasil = { pesan ->
                    // MENGIRIM hasil ke Beranda (tab Pengumuman), lalu kembali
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
            // MENERIMA id dari Daftar Pengumuman / Pengumuman Saya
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

        // ==================== FITUR PROFIL ====================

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