package com.example.grocerygo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grocery_items")
data class GroceryItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    // Integer cents keep prices exact: $3.25 is stored as 325.
    val priceCents: Long,
    val purchased: Boolean = false
) {
    val totalCents: Long get() = quantity * priceCents
}
