package com.example.grocerygo.data

import kotlinx.coroutines.flow.Flow

// A small repository keeps the ViewModel independent of Room.
interface GroceryRepository {
    fun getAllItems(): Flow<List<GroceryItem>>
    fun getBudget(): Flow<Long?>
    fun getFavorites(): Flow<List<FavoriteGrocery>>
    fun getHistory(): Flow<List<Purchase>>
    suspend fun setFavorite(item: GroceryItem, starred: Boolean)
    suspend fun removeFavorite(key: String)
    suspend fun insertAll(items: List<GroceryItem>)
    suspend fun restore(item: GroceryItem)
    suspend fun setBudget(cents: Long?)
    suspend fun insert(item: GroceryItem)
    suspend fun update(item: GroceryItem)
    suspend fun adjustQuantity(id: Int, amount: Int)
    suspend fun delete(id: Int): GroceryItem
    suspend fun setPurchased(id: Int, purchased: Boolean)
    suspend fun resetPurchased()
}

class OfflineGroceryRepository(private val dao: GroceryDao) : GroceryRepository {
    override fun getAllItems() = dao.getAllItems()
    override fun getBudget() = dao.getBudget()
    override suspend fun setBudget(cents: Long?) {
        if (cents == null) dao.clearBudget() else dao.setBudget(TripBudget(cents))
    }
    override fun getFavorites() = dao.getFavorites()
    override fun getHistory() = dao.getHistory()
    override suspend fun setFavorite(item: GroceryItem, starred: Boolean) {
        val key = favoriteKey(item.name)
        if (starred) dao.putFavorite(FavoriteGrocery(key, item.name, item.priceCents, item.aisle))
        else dao.removeFavorite(key)
    }
    override suspend fun removeFavorite(key: String) = dao.removeFavorite(key)
    override suspend fun insert(item: GroceryItem) = dao.saveItems(listOf(item))
    override suspend fun insertAll(items: List<GroceryItem>) = dao.saveItems(items)
    override suspend fun restore(item: GroceryItem) = dao.insert(item)
    override suspend fun update(item: GroceryItem) = dao.saveDetails(item)
    override suspend fun adjustQuantity(id: Int, amount: Int) = dao.adjustQuantity(id, amount)
    override suspend fun delete(id: Int) = dao.deleteForUndo(id)
    override suspend fun setPurchased(id: Int, purchased: Boolean) = dao.setPurchased(id, purchased)
    override suspend fun resetPurchased() = dao.completeTrip(System.currentTimeMillis())
}
