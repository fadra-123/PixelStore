package com.example.pixelstore

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.example.pixelstore.data.AppDatabase
import com.example.pixelstore.data.Game
import com.example.pixelstore.ui.components.BottomNav
import com.example.pixelstore.ui.components.GameCard
import com.example.pixelstore.ui.components.NavTab
import com.example.pixelstore.ui.components.SectionLabel
import com.example.pixelstore.ui.theme.PixelColors
import com.example.pixelstore.ui.theme.PixelStoreTheme
import com.example.pixelstore.ui.theme.PixelType
import kotlinx.coroutines.launch

class CatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false

        val db = AppDatabase.get(applicationContext)
        val gameDao = db.gameDao()

        setContent {
            PixelStoreTheme {
                val allGames by gameDao.getAll().collectAsState(initial = emptyList())
                val count by gameDao.count().collectAsState(initial = 0)

                var query by remember { mutableStateOf(TextFieldValue("")) }
                var filter by remember { mutableStateOf("Все") }

                val filtered = remember(allGames, query.text, filter) {
                    allGames.filter { g ->
                        val matchesQuery = query.text.isBlank() ||
                            g.title.contains(query.text, ignoreCase = true)
                        val matchesFilter = when (filter) {
                            "Все" -> true
                            "RPG" -> g.genre.contains("RPG", ignoreCase = true)
                            "Шутеры" -> g.genre.contains("SHOOTER", ignoreCase = true) ||
                                       g.genre.contains("ACTION", ignoreCase = true)
                            "Инди" -> g.genre.contains("INDIE", ignoreCase = true) ||
                                     g.genre.contains("PLATFORMER", ignoreCase = true) ||
                                     g.genre.contains("METROIDVANIA", ignoreCase = true) ||
                                     g.genre.contains("ROGUE", ignoreCase = true)
                            else -> true
                        }
                        matchesQuery && matchesFilter
                    }
                }

                CatalogScreen(
                    games = filtered,
                    countLabel = count,
                    query = query,
                    onQueryChange = { query = it },
                    activeFilter = filter,
                    onFilterChange = { filter = it },
                    onToggleWishlist = { id ->
                        lifecycleScope.launch { gameDao.toggleWishlist(id) }
                    }
                )
            }
        }
    }
}

@Composable
private fun CatalogScreen(
    games: List<Game>,
    countLabel: Int,
    query: TextFieldValue,
    onQueryChange: (TextFieldValue) -> Unit,
    activeFilter: String,
    onFilterChange: (String) -> Unit,
    onToggleWishlist: (Int) -> Unit
) {
    val ctx = LocalContext.current
    val filters = listOf("Все", "RPG", "Шутеры", "Инди")

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 20.dp, end = 20.dp, top = 52.dp, bottom = 8.dp)
        ) {
            SectionLabel("// $countLabel игр в базе")
            Spacer(Modifier.height(8.dp))
            Text(text = "Каталог", style = PixelType.H1Catalog)
            Spacer(Modifier.height(20.dp))

            // Search field
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(PixelColors.Surface)
                    .border(1.dp, PixelColors.Border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("⌕", color = PixelColors.TextSecondary, fontSize = 18.sp)
                Spacer(Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.text.isEmpty()) {
                        Text("Поиск игр...", style = PixelType.Body14.copy(color = PixelColors.TextSecondary))
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = PixelType.Body14.copy(color = PixelColors.TextPrimary),
                        cursorBrush = SolidColor(PixelColors.Lime),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(14.dp))

            // Filter chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { name ->
                    val active = name == activeFilter
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50.dp))
                            .background(if (active) PixelColors.Lime else PixelColors.Surface)
                            .then(
                                if (!active) Modifier.border(1.dp, PixelColors.Border, RoundedCornerShape(50.dp))
                                else Modifier
                            )
                            .clickable { onFilterChange(name) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(
                            text = name,
                            style = PixelType.Body13Bold.copy(
                                color = if (active) PixelColors.TextOnLime else PixelColors.TextSecondary
                            )
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            // Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(games, key = { it.id }) { game ->
                    GameCard(
                        game = game,
                        onClick = {
                            val i = Intent(ctx, GameDetailActivity::class.java)
                                .putExtra("gameId", game.id)
                            ctx.startActivity(i)
                        },
                        onToggleWishlist = { onToggleWishlist(game.id) }
                    )
                }
            }
        }
        BottomNav(active = NavTab.Catalog)
    }
}
