package com.example.grocerygo.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "purchase_history")
data class Purchase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val quantity: Int,
    val priceCents: Long,
    val aisle: String,
    val purchasedAt: Long
) {
    val totalCents: Long get() = quantity * priceCents
    fun toGrocery() = GroceryItem(name = name, quantity = quantity, priceCents = priceCents, aisle = aisle)
}
