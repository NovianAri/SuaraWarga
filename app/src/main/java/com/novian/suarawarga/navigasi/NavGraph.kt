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

// Daftar nama rute (alamat setiap screen)
object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val BERANDA = "beranda"
}

// Kunci untuk mengirim hasil dari RegisterScreen kembali ke LoginScreen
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
            // MENERIMA hasil yang dikirim balik oleh RegisterScreen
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
                    // MENGIRIM hasil ke screen sebelumnya (LoginScreen), lalu kembali
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set(KUNCI_EMAIL_TERDAFTAR, email)
                    navController.popBackStack()
                },
                onKeLogin = { navController.popBackStack() }
            )
        }

        composable(Rute.BERANDA) {
            BerandaSementara(
                onLogout = {
                    navController.navigate(Rute.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}

// SEMENTARA: nanti diganti BerandaScreen dengan bottom navigation
@Composable
private fun BerandaSementara(
    onLogout: () -> Unit,
    viewModel: AutentikasiViewModel = viewModel()
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login berhasil! (Beranda sementara)")
        Button(onClick = { viewModel.logout(onSelesai = onLogout) }) {
            Text("Keluar")
        }
    }
}