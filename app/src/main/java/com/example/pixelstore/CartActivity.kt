package com.example.pixelstore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.pixelstore.data.AppDatabase
import com.example.pixelstore.data.CartRow
import com.example.pixelstore.data.Game
import com.example.pixelstore.ui.components.BottomNav
import com.example.pixelstore.ui.components.NavTab
import com.example.pixelstore.ui.components.SectionLabel
import com.example.pixelstore.ui.components.formatPrice
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelStoreTheme
import com.example.pixelstore.ui.theme.PixelType
import com.example.pixelstore.ui.theme.parseHex
import kotlinx.coroutines.launch

class CartActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val db = AppDatabase.get(applicationContext)
        val cartDao = db.cartDao()
        val gameDao = db.gameDao()

        setContent {
            PixelStoreTheme {
                val cartRows by cartDao.getAll().collectAsState(initial = emptyList())
                val wishlist by gameDao.getWishlist().collectAsState(initial = emptyList())
                var tab by remember { mutableStateOf(CartTab.Cart) }

                CartScreen(
                    tab = tab,
                    onTabChange = { tab = it },
                    cart = cartRows,
                    wishlist = wishlist,
                    onRemoveCart = { id -> lifecycleScope.launch { cartDao.remove(id) } },
                    onToggleWish = { id -> lifecycleScope.launch { gameDao.toggleWishlist(id) } },
                    onCheckout = { lifecycleScope.launch { cartDao.clear() } }
                )
            }
        }
    }
}

enum class CartTab { Cart, Wishlist }

@Composable
private fun CartScreen(
    tab: CartTab,
    onTabChange: (CartTab) -> Unit,
    cart: List<CartRow>,
    wishlist: List<Game>,
    onRemoveCart: (Int) -> Unit,
    onToggleWish: (Int) -> Unit,
    onCheckout: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 20.dp)
        ) {
            SectionLabel("// твои покупки")
            Spacer(Modifier.height(8.dp))
            Text(text = "Корзина", style = PixelType.H1Catalog)
            Spacer(Modifier.height(20.dp))

            // Segmented control
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PixelColors.Surface)
                    .padding(4.dp)
            ) {
                SegmentButton(
                    label = "Корзина · ${cart.size}",
                    selected = tab == CartTab.Cart,
                    onClick = { onTabChange(CartTab.Cart) },
                    modifier = Modifier.weight(1f)
                )
                SegmentButton(
                    label = "Избранное · ${wishlist.size}",
                    selected = tab == CartTab.Wishlist,
                    onClick = { onTabChange(CartTab.Wishlist) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(20.dp))

            when (tab) {
                CartTab.Cart -> {
                    if (cart.isEmpty()) {
                        EmptyState(icon = "🛒", title = "Корзина пуста", subtitle = "Добавьте игры из каталога")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            cart.forEach { row ->
                                CartLineCart(row = row, onRemove = { onRemoveCart(row.cartId) })
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                        CartSummary(
                            subtotal = cart.sumOf { it.price },
                            discount = if (cart.isNotEmpty()) 400 else 0,
                            onCheckout = onCheckout
                        )
                    }
                }
                CartTab.Wishlist -> {
                    if (wishlist.isEmpty()) {
                        EmptyState(icon = "♥", title = "Пусто", subtitle = "Добавьте игры в избранное")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            wishlist.forEach { game ->
                                WishlistLine(game = game, onToggle = { onToggleWish(game.id) })
                            }
                        }
                    }
                }
            }
        }
        BottomNav(active = NavTab.Cart)
    }
}

@Composable
private fun SegmentButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PixelColors.Lime else androidx.compose.ui.graphics.Color.Transparent)
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = PixelType.Body13Bold.copy(
                color = if (selected) PixelColors.TextOnLime else PixelColors.TextSecondary
            )
        )
    }
}

@Composable
private fun CartLineCart(row: CartRow, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Thumbnail(start = row.gradient_start, end = row.gradient_end)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = row.title, style = PixelType.Body13Bold, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(text = row.genre.uppercase(), style = PixelType.MonoLabelSmall, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Text(text = formatPrice(row.price), style = PixelType.PriceMedium)
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Text("⊗", color = PixelColors.TextSecondary, fontSize = 22.sp)
        }
    }
}

@Composable
private fun WishlistLine(game: Game, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Thumbnail(start = game.gradientStart, end = game.gradientEnd)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = game.title, style = PixelType.Body13Bold, maxLines = 1)
            Spacer(Modifier.height(2.dp))
            Text(text = game.genre.uppercase(), style = PixelType.MonoLabelSmall, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Text(text = formatPrice(game.price), style = PixelType.PriceMedium)
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            Text("♥", color = PixelColors.Pink, fontSize = 22.sp)
        }
    }
}

@Composable
private fun Thumbnail(start: String, end: String) {
    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.linearGradient(colors = listOf(parseHex(start), parseHex(end)))
            )
    )
}

@Composable
private fun ColumnScope.EmptyState(icon: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 60.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = icon, fontSize = 48.sp)
        Spacer(Modifier.height(12.dp))
        Text(text = title, style = PixelType.CardTitle.copy(fontSize = 18.sp))
        Spacer(Modifier.height(6.dp))
        Text(text = subtitle, style = PixelType.Body13)
    }
}

@Composable
private fun CartSummary(subtotal: Int, discount: Int, onCheckout: () -> Unit) {
    val total = (subtotal - discount).coerceAtLeast(0)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(PixelColors.Surface)
            .border(1.dp, PixelColors.Border, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        SummaryRow("Подытог", formatPrice(subtotal))
        Spacer(Modifier.height(6.dp))
        SummaryRow("Скидка", "−${formatPrice(discount)}", valueColor = PixelColors.Lime)
        Spacer(Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(PixelColors.Border)
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("К оплате", style = PixelType.PriceLarge.copy(color = PixelColors.TextPrimary, fontSize = 16.sp))
            Text(text = formatPrice(total), style = PixelType.PriceLarge)
        }
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(PixelColors.Lime)
                .clickable { onCheckout() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = "Оформить заказ →", style = PixelType.ButtonLabel)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = PixelColors.TextPrimary) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = PixelType.Body13)
        Text(text = value, style = PixelType.Body13Bold.copy(color = valueColor))
    }
}
