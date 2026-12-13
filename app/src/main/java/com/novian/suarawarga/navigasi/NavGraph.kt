package com.novian.suarawarga.navigasi

import androidx.compose.foundation.layout.Arrangement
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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.novian.suarawarga.ui.autentikasi.AutentikasiViewModel
import com.novian.suarawarga.ui.autentikasi.LoginScreen
import com.novian.suarawarga.ui.autentikasi.RegisterScreen
import com.novian.suarawarga.ui.autentikasi.SplashScreen
import com.novian.suarawarga.ui.beranda.BerandaScreen
import com.novian.suarawarga.ui.pengumuman.DaftarPengumumanScreen


object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"
}

private const val KUNCI_EMAIL_TERDAFTAR = "email_terdaftar"

@Composable
fun NavGraph(navController: NavHostController = rememberNavController()) {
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
                    KontenSementara("Daftar Aduan\n(dikerjakan Shevia)", modifier)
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
    }
}

// SEMENTARA: diganti DaftarAduanScreen & DaftarPengumumanScreen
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