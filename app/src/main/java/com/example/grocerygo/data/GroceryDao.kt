package com.example.grocerygo.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items ORDER BY id DESC")
    fun getAllItems(): Flow<List<GroceryItem>>

    @Query("SELECT cents FROM trip_budget WHERE id = 1")
    fun getBudget(): Flow<Long?>

    @Upsert
    suspend fun setBudget(budget: TripBudget)

    @Query("DELETE FROM trip_budget WHERE id = 1")
    suspend fun clearBudget()

    @Insert
    suspend fun insert(item: GroceryItem)

    @Query("UPDATE grocery_items SET name = :name, quantity = :quantity, priceCents = :priceCents WHERE id = :id")
    suspend fun updateDetails(id: Int, name: String, quantity: Int, priceCents: Long): Int

    @Delete
    suspend fun delete(item: GroceryItem)

    @Query("UPDATE grocery_items SET purchased = 0 WHERE purchased = 1")
    suspend fun resetPurchased()

    @Query("UPDATE grocery_items SET purchased = :purchased WHERE id = :id")
    suspend fun setPurchased(id: Int, purchased: Boolean)
}
