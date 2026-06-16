package com.example.pixelstore.ui.theme

import androidx.compose.ui.graphics.Color

object PixelColors {
    val BgMain = Color(0xFF0A0B0F)
    val Surface = Color(0xFF181B23)
    val Border = Color(0xFF262B36)

    val Lime = Color(0xFFD4FF3A)
    val Pink = Color(0xFFFF4D7E)
    val Blue = Color(0xFF5B8CFF)
    val Amber = Color(0xFFF59E0B)

    val TextPrimary = Color(0xFFEDEFF5)
    val TextSecondary = Color(0xFF8A8F9B)
    val TextOnLime = Color(0xFF0A0B0F)
}

fun parseHex(hex: String, fallback: Color = PixelColors.Surface): Color {
    return try {
        val clean = hex.removePrefix("#")
        val argb = when (clean.length) {
            6 -> "FF$clean"
            8 -> clean
            else -> return fallback
        }
        Color(argb.toLong(16))
    } catch (e: Exception) {
        fallback
    }
}
