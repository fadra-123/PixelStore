package com.example.pixelstore

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.pixelstore.data.AppDatabase
import com.example.pixelstore.data.Game
import com.example.pixelstore.ui.components.SectionLabel
import com.example.pixelstore.ui.components.formatPrice
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelStoreTheme
import com.example.pixelstore.ui.theme.PixelType
import com.example.pixelstore.ui.theme.parseHex
import kotlinx.coroutines.launch

class GameDetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val gameId = intent.getIntExtra("gameId", -1)
        if (gameId == -1) {
            finish()
            return
        }

        val db = AppDatabase.get(applicationContext)
        val gameDao = db.gameDao()
        val cartDao = db.cartDao()

        setContent {
            PixelStoreTheme {
                val game by gameDao.getById(gameId).collectAsState(initial = null)
                val current = game
                if (current != null) {
                    GameDetailScreen(
                        game = current,
                        onBack = { finish() },
                        onToggleWishlist = {
                            lifecycleScope.launch { gameDao.toggleWishlist(current.id) }
                        },
                        onAddToCart = {
                            lifecycleScope.launch {
                                cartDao.add(current.id)
                                startActivity(Intent(this@GameDetailActivity, CartActivity::class.java))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GameDetailScreen(
    game: Game,
    onBack: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAddToCart: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(PixelColors.BgMain)) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .clip(RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(parseHex(game.gradientStart), parseHex(game.gradientEnd))
                        )
                    )
            ) {
                // dark overlay bottom 60%
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .fillMaxHeight(0.6f)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                1f to Color(0xFF0A0B0F).copy(alpha = 0.85f)
                            )
                        )
                )

                // Top row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 52.dp, start = 20.dp, end = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    CircleButton("←", onClick = onBack)
                    CircleButton("···", onClick = {})
                }

                // Bottom content
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
                ) {
                    Text("// РЕКОМЕНДУЕМ", style = PixelType.MonoLabelLime)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "${game.genre.uppercase()} · ${game.hours}Ч",
                        style = PixelType.MonoLabel
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(text = game.title, style = PixelType.H1Hero)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard("★ ${"%.1f".format(java.util.Locale.US, game.rating)}", "РЕЙТИНГ", Modifier.weight(1f))
                StatCard("~${game.hours}", "ЧАСОВ", Modifier.weight(1f))
                StatCard(game.age, "ВОЗРАСТ", Modifier.weight(1f))
            }

            Spacer(Modifier.height(28.dp))

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionLabel("// об игре")
                Spacer(Modifier.height(10.dp))
                Text(text = game.description, style = PixelType.Body14)
                Spacer(Modifier.height(24.dp))

                // Tag chips
                TagChipsRow(listOf("Одиночная", "Исследование", "Атмосфера", "Сюжет"))
                Spacer(Modifier.height(24.dp))
            }
        }

        // Sticky bottom bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(PixelColors.BgMain)
                .border(width = 1.dp, color = PixelColors.Border, shape = RoundedCornerShape(0.dp))
                .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column {
                Text("// CENA", style = PixelType.MonoLabelSmall)
                Spacer(Modifier.height(2.dp))
                Text(text = formatPrice(game.price), style = PixelType.PriceLarge)
            }
            // CTA button — растягивается
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PixelColors.Lime)
                    .clickable { onAddToCart() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "В корзину →",
                    style = PixelType.ButtonLabel
                )
            }
            // Heart button
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(PixelColors.Surface)
                    .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
                    .clickable { onToggleWishlist() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (game.isInWishlist) "♥" else "♡",
                    color = if (game.isInWishlist) PixelColors.Pink else PixelColors.TextPrimary,
                    fontSize = 22.sp
                )
            }
        }
    }
}

@Composable
private fun CircleButton(symbol: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(text = symbol, color = PixelColors.TextPrimary, fontSize = 18.sp)
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
            .padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, style = PixelType.StatValue)
        Spacer(Modifier.height(6.dp))
        Text(text = label, style = PixelType.MonoLabelSmall)
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun TagChipsRow(tags: List<String>) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { tag ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(PixelColors.Surface)
                    .border(1.dp, PixelColors.Border, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(text = tag, style = PixelType.Body13.copy(color = PixelColors.TextPrimary))
            }
        }
    }
}
