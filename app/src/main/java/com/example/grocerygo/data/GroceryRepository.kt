package com.example.grocerygo.data

import kotlinx.coroutines.flow.Flow

// A small repository keeps the ViewModel independent of Room.
interface GroceryRepository {
    fun getAllItems(): Flow<List<GroceryItem>>
    suspend fun insert(item: GroceryItem)
    suspend fun update(item: GroceryItem)
    suspend fun delete(item: GroceryItem)
    suspend fun setPurchased(id: Int, purchased: Boolean)
}

class OfflineGroceryRepository(private val dao: GroceryDao) : GroceryRepository {
    override fun getAllItems() = dao.getAllItems()
    override suspend fun insert(item: GroceryItem) = dao.insert(item)
    override suspend fun update(item: GroceryItem) = dao.update(item)
    override suspend fun delete(item: GroceryItem) = dao.delete(item)
    override suspend fun setPurchased(id: Int, purchased: Boolean) = dao.setPurchased(id, purchased)
}
