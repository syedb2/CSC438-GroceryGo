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

    @Insert
    suspend fun insertAll(items: List<GroceryItem>)

    @Query("UPDATE grocery_items SET name = :name, quantity = :quantity, priceCents = :priceCents, aisle = :aisle WHERE id = :id")
    suspend fun updateDetails(id: Int, name: String, quantity: Int, priceCents: Long, aisle: String): Int

    @Query("SELECT * FROM favorite_groceries ORDER BY normalizedName")
    fun getFavorites(): Flow<List<FavoriteGrocery>>

    @Upsert
    suspend fun putFavorite(item: FavoriteGrocery)

    @Query("DELETE FROM favorite_groceries WHERE normalizedName = :key")
    suspend fun removeFavorite(key: String)

    @Query("UPDATE favorite_groceries SET name = :name, priceCents = :price, aisle = :aisle WHERE normalizedName = :key")
    suspend fun refreshFavorite(key: String, name: String, price: Long, aisle: String)

    @Transaction
    suspend fun saveItems(items: List<GroceryItem>) {
        insertAll(items)
        items.forEach { refreshFavorite(favoriteKey(it.name), it.name, it.priceCents, it.aisle) }
    }

    @Transaction
    suspend fun saveDetails(item: GroceryItem) {
        check(updateDetails(item.id, item.name, item.quantity, item.priceCents, item.aisle) == 1)
        refreshFavorite(favoriteKey(item.name), item.name, item.priceCents, item.aisle)
    }

    @Query(
        "UPDATE grocery_items SET quantity = quantity + :amount WHERE id = :id " +
            "AND quantity + :amount BETWEEN $MIN_GROCERY_QUANTITY AND $MAX_GROCERY_QUANTITY"
    )
    suspend fun adjustQuantity(id: Int, amount: Int)

    @Query("SELECT * FROM grocery_items WHERE id = :id")
    suspend fun getItem(id: Int): GroceryItem?

    @Delete
    suspend fun delete(item: GroceryItem): Int

    @Transaction
    suspend fun deleteForUndo(id: Int): GroceryItem {
        val item = checkNotNull(getItem(id))
        check(delete(item) == 1)
        return item
    }

    @Query("SELECT * FROM purchase_history ORDER BY purchasedAt DESC, id DESC")
    fun getHistory(): Flow<List<Purchase>>

    @Query("INSERT INTO purchase_history (name, quantity, priceCents, aisle, purchasedAt) SELECT name, quantity, priceCents, aisle, :time FROM grocery_items WHERE purchased = 1")
    suspend fun archivePurchased(time: Long)

    @Transaction
    suspend fun completeTrip(time: Long) {
        archivePurchased(time)
        resetPurchased()
    }

    @Query("UPDATE grocery_items SET purchased = 0 WHERE purchased = 1")
    suspend fun resetPurchased()

    @Query("UPDATE grocery_items SET purchased = :purchased WHERE id = :id")
    suspend fun setPurchased(id: Int, purchased: Boolean)
}
