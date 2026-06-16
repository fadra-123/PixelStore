package com.example.pixelstore.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class CartRow(
    val cartId: Int,
    val id: Int,
    val title: String,
    val genre: String,
    val price: Int,
    val rating: Double,
    val badge: String?,
    val badge_color: String,
    val gradient_start: String,
    val gradient_end: String,
    val hours: Int,
    val age: String,
    val description: String,
    val is_in_wishlist: Boolean
)

@Dao
interface CartDao {

    @Query("""
        SELECT c.id AS cartId, g.id AS id, g.title AS title, g.genre AS genre,
               g.price AS price, g.rating AS rating, g.badge AS badge,
               g.badge_color AS badge_color, g.gradient_start AS gradient_start,
               g.gradient_end AS gradient_end, g.hours AS hours, g.age AS age,
               g.description AS description, g.is_in_wishlist AS is_in_wishlist
        FROM cart_items c
        INNER JOIN games g ON g.id = c.game_id
        ORDER BY c.added_at DESC
    """)
    fun getAll(): Flow<List<CartRow>>

    @Query("INSERT INTO cart_items (game_id, added_at) VALUES (:gameId, :addedAt)")
    suspend fun add(gameId: Int, addedAt: Long = System.currentTimeMillis())

    @Query("DELETE FROM cart_items WHERE id = :cartItemId")
    suspend fun remove(cartItemId: Int)

    @Query("DELETE FROM cart_items")
    suspend fun clear()

    @Query("SELECT COUNT(*) FROM cart_items")
    fun count(): Flow<Int>
}
