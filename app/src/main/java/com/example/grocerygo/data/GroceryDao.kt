package com.example.grocerygo.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GroceryDao {
    @Query("SELECT * FROM grocery_items ORDER BY id DESC")
    fun getAllItems(): Flow<List<GroceryItem>>

    @Insert
    suspend fun insert(item: GroceryItem)

    @Update
    suspend fun update(item: GroceryItem)

    @Delete
    suspend fun delete(item: GroceryItem)

    @Query("UPDATE grocery_items SET purchased = :purchased WHERE id = :id")
    suspend fun setPurchased(id: Int, purchased: Boolean)
}
