package com.example.pixelstore.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pixelstore.data.Game
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelType
import com.example.pixelstore.ui.theme.parseHex
import java.text.NumberFormat
import java.util.Locale

@Composable
fun GameCard(
    game: Game,
    onClick: () -> Unit,
    onToggleWishlist: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(16.dp))
            .clickable { onClick() }
    ) {
        // Cover
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            parseHex(game.gradientStart),
                            parseHex(game.gradientEnd)
                        )
                    )
                )
        ) {
            // wishlist heart top-left
            Box(
                modifier = Modifier
                    .padding(8.dp)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable { onToggleWishlist() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (game.isInWishlist) "♥" else "♡",
                    color = if (game.isInWishlist) PixelColors.Pink else PixelColors.TextPrimary,
                    fontSize = 14.sp
                )
            }

            // badge top-right
            game.badge?.let { badge ->
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(parseHex(game.badgeColor))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = badge,
                        style = PixelType.MonoBadge
                    )
                }
            }
        }

        // Info
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = game.title,
                style = PixelType.Body13Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = game.genre.uppercase(),
                style = PixelType.MonoLabelSmall,
                maxLines = 1
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatPrice(game.price),
                    style = PixelType.PriceMedium
                )
                Text(
                    text = "★ ${"%.1f".format(Locale.US, game.rating)}",
                    style = PixelType.PriceMedium.copy(fontSize = 12.sp)
                )
            }
        }
    }
}

fun formatPrice(price: Int): String {
    val nf = NumberFormat.getInstance(Locale("ru", "RU"))
    return "${nf.format(price)} ₽"
}
