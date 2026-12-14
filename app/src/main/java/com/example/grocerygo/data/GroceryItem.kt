package com.example.grocerygo.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

internal const val MIN_GROCERY_QUANTITY = 1
internal const val MAX_GROCERY_QUANTITY = 9999

@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    // Integer cents keep prices exact: $3.25 is stored as 325.
    val priceCents: Long,
    val purchased: Boolean = false,
    @ColumnInfo(defaultValue = "'OTHER'") val aisle: String = Aisle.OTHER.name
) {
    val totalCents: Long get() = quantity * priceCents
}
