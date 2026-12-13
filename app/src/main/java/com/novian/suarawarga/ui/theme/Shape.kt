package com.novian.suarawarga.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// Sudut kecil & konsisten: tegas, tidak berbentuk pil
val Shapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),   // kolom isian
    small = RoundedCornerShape(6.dp),        // tombol, avatar
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),       // wadah daftar
    extraLarge = RoundedCornerShape(16.dp)   // dialog
)