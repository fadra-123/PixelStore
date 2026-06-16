package com.example.pixelstore.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class Game(
    @PrimaryKey(autoGenerate = false)
    val id: Int,
    val title: String,
    val genre: String,
    val price: Int,
    val rating: Double,
    val badge: String?,
    @ColumnInfo(name = "badge_color") val badgeColor: String,
    @ColumnInfo(name = "gradient_start") val gradientStart: String,
    @ColumnInfo(name = "gradient_end") val gradientEnd: String,
    val hours: Int,
    val age: String,
    val description: String,
    @ColumnInfo(name = "is_in_wishlist") val isInWishlist: Boolean = false
)
