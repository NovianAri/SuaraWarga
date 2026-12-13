package com.novian.suarawarga.ui.beranda

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

enum class TabBeranda(val label: String, val ikon: String) {
    ADUAN("Aduan", "📢"),
    PENGUMUMAN("Pengumuman", "📣"),
    PROFIL("Profil", "👤")
}

@Composable
fun BerandaScreen(
    // Isi setiap tab dikirim dari NavGraph, jadi Beranda tidak perlu tahu detail tiap fitur
    kontenAduan: @Composable (Modifier) -> Unit,
    kontenPengumuman: @Composable (Modifier) -> Unit,
    kontenProfil: @Composable (Modifier) -> Unit
) {
    // rememberSaveable: tab yang aktif tetap sama saat layar dirotasi
    var tabAktif by rememberSaveable { mutableStateOf(TabBeranda.ADUAN) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                TabBeranda.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = tabAktif == tab,
                        onClick = { tabAktif = tab },
                        icon = { Text(tab.ikon) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        val modifier = Modifier.padding(innerPadding)
        when (tabAktif) {
            TabBeranda.ADUAN -> kontenAduan(modifier)
            TabBeranda.PENGUMUMAN -> kontenPengumuman(modifier)
            TabBeranda.PROFIL -> kontenProfil(modifier)
        }
    }
}