package com.example.pixelstore.ui.components

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelType

/**
 * "// какой-то текст" — серая моноширинная подпись. Принимает уже отформатированный текст или просто слово.
 */
@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    lime: Boolean = false
) {
    val display = if (text.startsWith("//")) text.uppercase() else "// ${text}".uppercase()
    Text(
        text = display,
        style = if (lime) PixelType.MonoLabel.copy(color = PixelColors.Lime) else PixelType.MonoLabel,
        modifier = modifier
    )
}
