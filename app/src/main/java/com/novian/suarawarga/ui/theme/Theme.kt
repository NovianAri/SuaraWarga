package com.novian.suarawarga.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SkemaTerang = lightColorScheme(
    primary = Espresso,
    onPrimary = KremLatar,
    primaryContainer = Pasir,
    onPrimaryContainer = Espresso,
    secondary = Kayu,
    onSecondary = Color.White,
    secondaryContainer = PasirMuda,
    onSecondaryContainer = Espresso,
    tertiary = Terakota,
    onTertiary = Color.White,
    tertiaryContainer = TerakotaMuda,
    onTertiaryContainer = TerakotaTua,
    error = Color(0xFFB3261E),
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    background = KremLatar,
    onBackground = TeksUtama,
    surface = KremLatar,
    onSurface = TeksUtama,
    surfaceVariant = PasirMuda,
    onSurfaceVariant = TeksSekunder,
    outline = GarisHangat,
    outlineVariant = GarisHalusHangat,
    surfaceContainerLowest = KremTerang,
    surfaceContainerLow = KremGrup,
    surfaceContainer = Color(0xFFEDE5DB),
    surfaceContainerHigh = Color(0xFFE7DED3),
    surfaceContainerHighest = Color(0xFFE1D7CB)
)

private val SkemaGelap = darkColorScheme(
    primary = PasirMalam,
    onPrimary = TeksUtama,
    primaryContainer = Color(0xFF4A3D33),
    onPrimaryContainer = PasirMalam,
    secondary = Color(0xFFC9BBAD),
    onSecondary = TeksUtama,
    secondaryContainer = Color(0xFF3E352E),
    onSecondaryContainer = PasirMalam,
    tertiary = TerakotaMalam,
    onTertiary = Color(0xFF3D1A08),
    tertiaryContainer = Color(0xFF6B3218),
    onTertiaryContainer = Color(0xFFFBE3D6),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    background = LatarMalam,
    onBackground = TeksMalam,
    surface = LatarMalam,
    onSurface = TeksMalam,
    surfaceVariant = Color(0xFF3A332D),
    onSurfaceVariant = TeksSekunderMalam,
    outline = Color(0xFF5B5148),
    outlineVariant = Color(0xFF3A332D),
    surfaceContainerLowest = Color(0xFF151210),
    surfaceContainerLow = GrupMalam,
    surfaceContainer = Color(0xFF2A2521),
    surfaceContainerHigh = Color(0xFF332D28),
    surfaceContainerHighest = Color(0xFF3D3630)
)

@Composable
fun SuaraWargaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Dynamic color sengaja tidak dipakai: identitas warna SuaraWarga
    // harus sama di semua HP, tidak ikut wallpaper pengguna
    MaterialTheme(
        colorScheme = if (darkTheme) SkemaGelap else SkemaTerang,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}