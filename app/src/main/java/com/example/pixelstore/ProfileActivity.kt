package com.example.pixelstore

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

class ProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val db = AppDatabase.get(applicationContext)
        val gameDao = db.gameDao()

        setContent {
            PixelStoreTheme {
                val libraryCount by gameDao.count().collectAsState(initial = 0)
                val wishCount by gameDao.getWishlist().map { it.size }.collectAsState(initial = 0)
                ProfileScreen(libraryCount = libraryCount, wishCount = wishCount)
            }
        }
    }
}

private data class MenuItem(
    val icon: String,
    val label: String,
    val value: String,
    val showArrow: Boolean
)

@Composable
private fun ProfileScreen(libraryCount: Int, wishCount: Int) {
    val ctx = LocalContext.current

    val menu = listOf(
        MenuItem("♥", "Моя библиотека", libraryCount.toString(), false),
        MenuItem("⌖", "История заказов", "7", false),
        MenuItem("⚙", "Настройки", "›", true),
        MenuItem("↗", "Выйти", "›", true)
    )

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 16.dp)
        ) {
            SectionLabel("// твой профиль")
            Spacer(Modifier.height(4.dp))
            Text(text = "О себе", style = PixelType.H1Catalog)
            Spacer(Modifier.height(28.dp))

            // Profile hero
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(PixelColors.Pink, PixelColors.Blue, PixelColors.Lime)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "fa",
                        style = PixelType.Logo.copy(fontSize = 24.sp, color = PixelColors.TextOnLime)
                    )
                }
                Spacer(Modifier.height(12.dp))
                Text(text = "fadra123", style = PixelType.CardTitle)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "// GAMER · LVL 47",
                    style = PixelType.MonoLabelLime
                )
            }

            Spacer(Modifier.height(28.dp))

            // Stats row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileStat(libraryCount.toString(), "Игр", Modifier.weight(1f))
                ProfileStat("316ч", "Часов", Modifier.weight(1f))
                ProfileStat(wishCount.toString(), "В избранном", Modifier.weight(1f))
            }

            Spacer(Modifier.height(32.dp))

            SectionLabel("// Меню")
            Spacer(Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                menu.forEach { item ->
                    MenuRow(item = item, onClick = {
                        Toast.makeText(ctx, "${item.label} — скоро", Toast.LENGTH_SHORT).show()
                    })
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "// PIXEL.STORE V2.4.1",
                    style = PixelType.MonoLabelSmall.copy(color = PixelColors.Border)
                )
            }
        }
        BottomNav(active = NavTab.Profile)
    }
}

@Composable
private fun ProfileStat(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
            .padding(vertical = 14.dp, horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = value, style = PixelType.StatValue.copy(fontSize = 18.sp))
        Spacer(Modifier.height(4.dp))
        Text(text = label, style = PixelType.Body13.copy(fontSize = 12.sp))
    }
}

@Composable
private fun MenuRow(item: MenuItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.icon,
            color = PixelColors.TextSecondary,
            fontSize = 18.sp,
            modifier = Modifier.width(24.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = item.label,
            style = PixelType.Body15.copy(color = PixelColors.TextPrimary),
            modifier = Modifier.weight(1f)
        )
        if (item.showArrow) {
            Text(text = item.value, style = PixelType.Body15.copy(color = PixelColors.TextSecondary, fontSize = 18.sp))
        } else {
            Text(text = item.value, style = PixelType.PriceMedium)
        }
    }
}
