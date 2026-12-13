package com.novian.suarawarga.ui.beranda

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.novian.suarawarga.ui.komponen.Ikon
import dev.vicart.compose.material.symbols.MaterialSymbols
import dev.vicart.compose.material.symbols.SymbolIcon

enum class TabBeranda(val label: String, val ikon: SymbolIcon) {
    ADUAN("Aduan", MaterialSymbols.REPORT),
    PENGUMUMAN("Pengumuman", MaterialSymbols.CAMPAIGN),
    PROFIL("Profil", MaterialSymbols.PERSON)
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
            Column {
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    TabBeranda.entries.forEach { tab ->
                        val aktif = tabAktif == tab
                        NavigationBarItem(
                            selected = aktif,
                            onClick = { tabAktif = tab },
                            icon = { Ikon(ikon = tab.ikon, terisi = aktif) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent,   // tanpa kapsul
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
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