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

object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"

    // Fitur Aduan (Shevia)
    const val TAMBAH_ADUAN = "tambah_aduan"
    const val DETAIL_ADUAN = "detail_aduan/{id}"
    const val EDIT_ADUAN = "edit_aduan/{id}"
    fun detailAduan(id: Long) = "detail_aduan/$id"
    fun editAduan(id: Long) = "edit_aduan/$id"
    const val ADUAN_SAYA = "aduan_saya"
}

private const val KUNCI_EMAIL_TERDAFTAR = "email_terdaftar"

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

        composable(Rute.BERANDA) {
            BerandaScreen(
                kontenAduan = { modifier ->
                    // Daftar Aduan (Shevia), tampil sebagai tab di Beranda
                    Box(modifier = modifier) {
                        DaftarAduanScreen(
                            viewModel = aduanViewModel,
                            onTambahAduan = { navController.navigate(Rute.TAMBAH_ADUAN) },
                            onAduanDipilih = { id -> navController.navigate(Rute.detailAduan(id)) },
                            onAduanSaya = { navController.navigate(Rute.ADUAN_SAYA) }
                        )
                    }
                },
                kontenPengumuman = { modifier ->
                    DaftarPengumumanScreen(
                        modifier = modifier,
                        onBukaDetail = { /* diisi di langkah Detail */ },
                        onTambah = { /* diisi di langkah berikutnya */ },
                        onKePengumumanSaya = { /* diisi di langkah PengumumanSaya */ }
                    )
                },
                kontenProfil = { modifier ->
                    ProfilSementara(
                        modifier = modifier,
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
                onSelesai = { navController.popBackStack() }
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