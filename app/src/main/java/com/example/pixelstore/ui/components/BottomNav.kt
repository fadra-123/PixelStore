package com.example.pixelstore.ui.components

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pixelstore.CartActivity
import com.example.pixelstore.CatalogActivity
import com.example.pixelstore.MainActivity
import com.example.pixelstore.ProfileActivity
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelType

enum class NavTab { Home, Catalog, Cart, Profile }

@Composable
fun BottomNav(active: NavTab) {
    val ctx = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PixelColors.Surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(PixelColors.Border)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            NavItem("◉", "Главная", NavTab.Home, active) { go(ctx, MainActivity::class.java) }
            NavItem("▦", "Каталог", NavTab.Catalog, active) { go(ctx, CatalogActivity::class.java) }
            NavItem("♥", "Корзина", NavTab.Cart, active) { go(ctx, CartActivity::class.java) }
            NavItem("◐", "Профиль", NavTab.Profile, active) { go(ctx, ProfileActivity::class.java) }
        }
    }
}

@Composable
private fun RowScope.NavItem(
    icon: String,
    label: String,
    self: NavTab,
    active: NavTab,
    onClick: () -> Unit
) {
    val isActive = self == active
    val color = if (isActive) PixelColors.Lime else PixelColors.TextSecondary
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = !isActive) { onClick() }
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = icon,
            style = TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = color
            )
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = PixelType.MonoLabelSmall.copy(color = color)
        )
    }
}

private fun <T> go(ctx: Context, cls: Class<T>) {
    val intent = Intent(ctx, cls).apply {
        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
    }
    ctx.startActivity(intent)
}
