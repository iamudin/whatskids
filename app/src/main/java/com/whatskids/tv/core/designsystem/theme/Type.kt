package com.whatskids.tv.core.designsystem.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography
import com.whatskids.tv.R

private val Poppins = FontFamily(
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_bold, FontWeight.Bold),
)

private fun poppins(size: Int, lineHeight: Int, weight: FontWeight) = TextStyle(
    fontFamily = Poppins,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
)

/** Ukuran terkecil 18sp (36px pada TV 1080p) supaya terbaca dari jarak sofa. */
internal val WhatsKidsTypography = Typography(
    displayLarge = poppins(size = 48, lineHeight = 56, weight = FontWeight.Bold),
    displayMedium = poppins(size = 40, lineHeight = 48, weight = FontWeight.Bold),
    displaySmall = poppins(size = 36, lineHeight = 44, weight = FontWeight.Bold),
    headlineLarge = poppins(size = 32, lineHeight = 40, weight = FontWeight.Bold),
    headlineMedium = poppins(size = 28, lineHeight = 36, weight = FontWeight.Bold),
    headlineSmall = poppins(size = 24, lineHeight = 32, weight = FontWeight.Bold),
    titleLarge = poppins(size = 22, lineHeight = 28, weight = FontWeight.Bold),
    titleMedium = poppins(size = 20, lineHeight = 26, weight = FontWeight.Bold),
    titleSmall = poppins(size = 18, lineHeight = 24, weight = FontWeight.Bold),
    bodyLarge = poppins(size = 20, lineHeight = 28, weight = FontWeight.Medium),
    bodyMedium = poppins(size = 18, lineHeight = 26, weight = FontWeight.Medium),
    bodySmall = poppins(size = 18, lineHeight = 26, weight = FontWeight.Medium),
    labelLarge = poppins(size = 20, lineHeight = 26, weight = FontWeight.Bold),
    labelMedium = poppins(size = 18, lineHeight = 24, weight = FontWeight.Bold),
    labelSmall = poppins(size = 18, lineHeight = 24, weight = FontWeight.Bold),
)
