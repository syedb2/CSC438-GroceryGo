package com.example.grocerygo.data

import kotlinx.coroutines.flow.Flow

// A small repository keeps the ViewModel independent of Room.
interface GroceryRepository {
    fun getAllItems(): Flow<List<GroceryItem>>
    fun getBudget(): Flow<Long?>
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
    override suspend fun insert(item: GroceryItem) = dao.insert(item)
    override suspend fun update(item: GroceryItem) {
        check(dao.updateDetails(item.id, item.name, item.quantity, item.priceCents) == 1)
    }
    override suspend fun adjustQuantity(id: Int, amount: Int) = dao.adjustQuantity(id, amount)
    override suspend fun delete(id: Int) = dao.deleteForUndo(id)
    override suspend fun setPurchased(id: Int, purchased: Boolean) = dao.setPurchased(id, purchased)
    override suspend fun resetPurchased() = dao.resetPurchased()
}
