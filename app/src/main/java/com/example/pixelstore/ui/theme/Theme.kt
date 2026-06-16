package com.example.pixelstore.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private val DarkColors = darkColorScheme(
    background = PixelColors.BgMain,
    surface = PixelColors.Surface,
    primary = PixelColors.Lime,
    onPrimary = PixelColors.TextOnLime,
    onBackground = PixelColors.TextPrimary,
    onSurface = PixelColors.TextPrimary
)

@Composable
fun PixelStoreTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PixelColors.BgMain)
            ) {
                content()
            }
        }
    )
}
