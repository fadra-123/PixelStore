package com.example.pixelstore

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.pixelstore.data.AppDatabase
import com.example.pixelstore.ui.components.BottomNav
import com.example.pixelstore.ui.components.NavTab
import com.example.pixelstore.ui.components.SectionLabel
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelStoreTheme
import com.example.pixelstore.ui.theme.PixelType
import kotlinx.coroutines.flow.map

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val db = AppDatabase.get(applicationContext)

        setContent {
            PixelStoreTheme {
                val gamesCount by db.gameDao().count().collectAsState(initial = 0)
                val wishCount by db.gameDao().getWishlist().map { it.size }.collectAsState(initial = 0)
                val cartCount by db.cartDao().count().collectAsState(initial = 0)
                HomeScreen(gamesCount, wishCount, cartCount)
            }
        }
    }
}

@Composable
private fun HomeScreen(gamesCount: Int, wishCount: Int, cartCount: Int) {
    val ctx = LocalContext.current
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("PIXEL")
                        withStyle(SpanStyle(color = PixelColors.Lime)) { append(".") }
                    },
                    style = PixelType.Logo
                )
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PixelColors.Pink, PixelColors.Blue, PixelColors.Lime)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("AK", style = PixelType.Logo.copy(fontSize = 12.sp, color = PixelColors.TextOnLime))
                }
            }

            Spacer(Modifier.height(32.dp))
            SectionLabel("// добро пожаловать")
            Spacer(Modifier.height(8.dp))
            Text(
                text = buildAnnotatedString {
                    append("Готов выбрать\n")
                    append("новую ")
                    withStyle(SpanStyle(color = PixelColors.Lime)) { append("игру") }
                    append("?")
                },
                style = PixelType.H1Home
            )
            Spacer(Modifier.height(36.dp))

            HomeCard(
                index = "01",
                title = "Каталог игр",
                subtitle = if (gamesCount > 0) "$gamesCount игр · Все жанры · Новинки" else "Все жанры · Новинки",
                lime = true,
                onClick = { ctx.startActivity(Intent(ctx, CatalogActivity::class.java)) }
            )
            Spacer(Modifier.height(14.dp))
            HomeCard(
                index = "02",
                title = "Избранное и корзина",
                subtitle = "$wishCount в избранном · $cartCount в корзине",
                accent = "♥",
                accentColor = PixelColors.Pink,
                onClick = { ctx.startActivity(Intent(ctx, CartActivity::class.java)) }
            )
            Spacer(Modifier.height(14.dp))
            HomeCard(
                index = "03",
                title = "О себе",
                subtitle = "Профиль · LVL 47 · Статистика",
                accent = "◐",
                accentColor = PixelColors.Blue,
                onClick = { ctx.startActivity(Intent(ctx, ProfileActivity::class.java)) }
            )
            Spacer(Modifier.height(20.dp))
        }
        BottomNav(active = NavTab.Home)
    }
}

@Composable
private fun HomeCard(
    index: String,
    title: String,
    subtitle: String,
    lime: Boolean = false,
    accent: String? = null,
    accentColor: androidx.compose.ui.graphics.Color = PixelColors.Pink,
    onClick: () -> Unit
) {
    val bg = if (lime) PixelColors.Lime else PixelColors.Surface
    val textColor = if (lime) PixelColors.TextOnLime else PixelColors.TextPrimary
    val mutedColor = if (lime) PixelColors.TextOnLime.copy(alpha = 0.65f) else PixelColors.TextSecondary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(bg)
            .then(if (!lime) Modifier.border(1.dp, PixelColors.Border, RoundedCornerShape(22.dp)) else Modifier)
            .clickable { onClick() }
            .padding(horizontal = 22.dp, vertical = 24.dp)
    ) {
        Column {
            Text(
                text = index,
                style = PixelType.MonoLabel.copy(
                    color = if (lime) PixelColors.TextOnLime.copy(alpha = 0.5f) else PixelColors.TextSecondary
                )
            )
            Spacer(Modifier.height(8.dp))
            Text(text = title, style = PixelType.CardTitle.copy(color = textColor))
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, style = PixelType.Body13.copy(color = mutedColor))
        }

        // Accent symbol top-right
        accent?.let {
            Text(
                text = it,
                color = accentColor,
                fontSize = 24.sp,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }

        // Arrow circle bottom-right
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(36.dp)
                .clip(CircleShape)
                .background(if (lime) PixelColors.BgMain else PixelColors.Border),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "→",
                color = if (lime) PixelColors.Lime else PixelColors.TextPrimary,
                fontSize = 16.sp
            )
        }
    }
}
