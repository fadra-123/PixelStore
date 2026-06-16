package com.example.pixelstore.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {

    @Query("SELECT * FROM games ORDER BY id ASC")
    fun getAll(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    fun getById(id: Int): Flow<Game?>

    @Query("SELECT * FROM games WHERE id = :id LIMIT 1")
    suspend fun getByIdOnce(id: Int): Game?

    @Query("SELECT * FROM games WHERE LOWER(title) LIKE '%' || LOWER(:query) || '%' ORDER BY id ASC")
    fun searchByTitle(query: String): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE LOWER(genre) LIKE '%' || LOWER(:genre) || '%' ORDER BY id ASC")
    fun getByGenre(genre: String): Flow<List<Game>>

    @Query("UPDATE games SET is_in_wishlist = NOT is_in_wishlist WHERE id = :id")
    suspend fun toggleWishlist(id: Int)

    @Query("SELECT * FROM games WHERE is_in_wishlist = 1 ORDER BY id ASC")
    fun getWishlist(): Flow<List<Game>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<Game>)

    @Query("SELECT COUNT(*) FROM games")
    fun count(): Flow<Int>

    @Query("SELECT COUNT(*) FROM games")
    suspend fun countOnce(): Int
}
