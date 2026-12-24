package com.whatskids.tv.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.tv.material3.lightColorScheme

/** Palet terpusat. Layar tidak boleh menulis kode warna sendiri. */
object WhatsKidsColors {
    val Navy = Color(0xFF1F2A5A)
    val NavySoft = Color(0xFF465082)
    val SkyLight = Color(0xFFEAF5FF)
    val CreamLight = Color(0xFFFFF6E2)
    val White = Color(0xFFFFFFFF)
    val Error = Color(0xFFB3261E)

    val Sunny = Color(0xFFFFC83D)
    val Coral = Color(0xFFFF9A73)
    val Sky = Color(0xFF6CC3FF)
    val Lavender = Color(0xFFBBA4FA)
    val Pink = Color(0xFFFF9FC4)
    val Mint = Color(0xFF6BD8AA)

    /** Penunjuk di lembar gambar: tidak ada di palet cat, jadi tidak pernah tersamar. */
    val Focus = Color(0xFFFF5A1F)

    val HeroStart = Color(0xFFC4E6FF)
    val HeroEnd = Color(0xFFE3D9FF)
}

internal val WhatsKidsColorScheme = lightColorScheme(
    primary = WhatsKidsColors.Navy,
    onPrimary = WhatsKidsColors.White,
    secondary = WhatsKidsColors.Sunny,
    onSecondary = WhatsKidsColors.Navy,
    background = WhatsKidsColors.SkyLight,
    onBackground = WhatsKidsColors.Navy,
    surface = WhatsKidsColors.White,
    onSurface = WhatsKidsColors.Navy,
    surfaceVariant = WhatsKidsColors.CreamLight,
    onSurfaceVariant = WhatsKidsColors.NavySoft,
    error = WhatsKidsColors.Error,
    onError = WhatsKidsColors.White,
    border = WhatsKidsColors.Navy,
)
