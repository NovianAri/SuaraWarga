package com.novian.suarawarga.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.novian.suarawarga.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

// Ukuran mengikuti standar Material 3; yang diubah hanya jenis huruf & ketebalan
private val bawaan = Typography()

val Typography = Typography(
    displayLarge = bawaan.displayLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
    displayMedium = bawaan.displayMedium.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
    displaySmall = bawaan.displaySmall.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
    headlineLarge = bawaan.headlineLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
    headlineMedium = bawaan.headlineMedium.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
    headlineSmall = bawaan.headlineSmall.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold),
    titleLarge = bawaan.titleLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold),
    titleMedium = bawaan.titleMedium.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold),
    titleSmall = bawaan.titleSmall.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold),
    bodyLarge = bawaan.bodyLarge.copy(fontFamily = PlusJakartaSans),
    bodyMedium = bawaan.bodyMedium.copy(fontFamily = PlusJakartaSans),
    bodySmall = bawaan.bodySmall.copy(fontFamily = PlusJakartaSans),
    labelLarge = bawaan.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold),
    labelMedium = bawaan.labelMedium.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium),
    labelSmall = bawaan.labelSmall.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Medium)
)