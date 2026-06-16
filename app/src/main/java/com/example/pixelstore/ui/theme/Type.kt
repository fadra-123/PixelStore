package com.example.pixelstore.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * Шрифты:
 * Целевые — Unbounded (заголовки), Manrope (тело), JetBrains Mono (моноширинные подписи).
 *
 * В этом проекте используются системные fallback-семейства (SansSerif/Monospace),
 * чтобы проект собирался и запускался без сетевой загрузки.
 *
 * Чтобы подключить настоящие шрифты — положи .ttf в app/src/main/res/font/
 * (например unbounded_extrabold.ttf, manrope_regular.ttf, jetbrains_mono_medium.ttf),
 * затем замени значения FontFamily ниже на FontFamily(Font(R.font.unbounded_extrabold, ...)).
 */
object PixelFonts {
    val Display: FontFamily = FontFamily.SansSerif      // Unbounded
    val Body: FontFamily = FontFamily.SansSerif         // Manrope
    val Mono: FontFamily = FontFamily.Monospace         // JetBrains Mono
}

object PixelType {

    // Заголовки (Unbounded ExtraBold)
    val H1Catalog = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 30.sp,
        letterSpacing = (-0.04).em,
        color = PixelColors.TextPrimary,
        lineHeight = 34.sp
    )

    val H1Home = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 28.sp,
        letterSpacing = (-0.04).em,
        color = PixelColors.TextPrimary,
        lineHeight = 32.sp
    )

    val H1Hero = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        letterSpacing = (-0.04).em,
        color = PixelColors.TextPrimary,
        lineHeight = 30.sp
    )

    val Logo = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        letterSpacing = (-0.03).em,
        color = PixelColors.TextPrimary
    )

    val PriceLarge = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        letterSpacing = (-0.03).em,
        color = PixelColors.Lime
    )

    val PriceMedium = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 14.sp,
        letterSpacing = (-0.02).em,
        color = PixelColors.Lime
    )

    val CardTitle = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        letterSpacing = (-0.03).em,
        color = PixelColors.TextPrimary
    )

    val StatValue = TextStyle(
        fontFamily = PixelFonts.Display,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        letterSpacing = (-0.02).em,
        color = PixelColors.Lime
    )

    // Тело (Manrope)
    val Body14 = TextStyle(
        fontFamily = PixelFonts.Body,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = PixelColors.TextSecondary,
        lineHeight = 23.sp
    )

    val Body13Bold = TextStyle(
        fontFamily = PixelFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        color = PixelColors.TextPrimary
    )

    val Body13 = TextStyle(
        fontFamily = PixelFonts.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        color = PixelColors.TextSecondary
    )

    val Body15 = TextStyle(
        fontFamily = PixelFonts.Body,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        color = PixelColors.TextPrimary
    )

    val ButtonLabel = TextStyle(
        fontFamily = PixelFonts.Body,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        color = PixelColors.TextOnLime
    )

    // Mono (JetBrains Mono)
    val MonoLabel = TextStyle(
        fontFamily = PixelFonts.Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        letterSpacing = 0.15.em,
        color = PixelColors.TextSecondary
    )

    val MonoLabelSmall = TextStyle(
        fontFamily = PixelFonts.Mono,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        letterSpacing = 0.12.em,
        color = PixelColors.TextSecondary
    )

    val MonoBadge = TextStyle(
        fontFamily = PixelFonts.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 10.sp,
        letterSpacing = 0.10.em,
        color = PixelColors.TextOnLime
    )

    val MonoLabelLime = TextStyle(
        fontFamily = PixelFonts.Mono,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.15.em,
        color = PixelColors.Lime
    )
}
