package com.example.grocerygo.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Locale

@Entity(tableName = "favorite_groceries")
data class FavoriteGrocery(
    @PrimaryKey val normalizedName: String,
    val name: String,
    val priceCents: Long,
    val aisle: String
)

private val extraSpaces = Regex("\\s+")

fun favoriteKey(name: String): String =
    name.trim().replace(extraSpaces, " ").lowercase(Locale.ROOT)
