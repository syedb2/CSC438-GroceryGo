package com.example.grocerygo.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.grocerygo.data.FavoriteGrocery
import com.example.grocerygo.data.GroceryItem
import com.example.grocerygo.data.GroceryRepository
import com.example.grocerygo.data.Purchase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class GroceryUiState(
    val items: List<GroceryItem> = emptyList(),
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    val budgetCents: Long? = null,
    val favorites: List<FavoriteGrocery> = emptyList(),
    val history: List<Purchase> = emptyList()
) {
    val totalCents: Long get() = items.sumOf { it.totalCents }
    val purchasedCount: Int get() = items.count { it.purchased }
    val toBuyCents: Long get() = items.sumOf { if (it.purchased) 0L else it.totalCents }
}

class GroceryViewModel(private val repository: GroceryRepository) : ViewModel() {
    val uiState = combine(
        repository.getAllItems(), repository.getBudget(), repository.getFavorites(), repository.getHistory()
    ) { items, budget, favorites, history ->
        GroceryUiState(items = items, loading = false, budgetCents = budget, favorites = favorites, history = history)
    }
        .catch { emit(GroceryUiState(loading = false, loadFailed = true)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GroceryUiState())

    var busy by mutableStateOf(false)
        private set
    var writeFailed by mutableStateOf(false)
        private set

    var recentlyDeleted by mutableStateOf<GroceryItem?>(null)
        private set

    fun save(input: ItemInput, original: GroceryItem? = null, onSaved: () -> Unit) {
        if (!input.isValid) return
        val item = input.toItem(original?.id ?: 0, original?.purchased ?: false)
        perform(onSaved) {
            if (original == null) repository.insert(item) else repository.update(item)
        }
    }

    fun setFavorite(item: GroceryItem, starred: Boolean) = perform {
        repository.setFavorite(item, starred)
    }

    fun removeFavorite(key: String) = perform { repository.removeFavorite(key) }

    fun importItems(inputs: List<ItemInput>, onSaved: () -> Unit) {
        if (inputs.isEmpty() || inputs.any { !it.isValid }) return
        perform(onSaved) { repository.insertAll(inputs.map { it.toItem() }) }
    }

    fun setPurchased(item: GroceryItem, purchased: Boolean) = perform {
        repository.setPurchased(item.id, purchased)
    }

    fun startNextTrip(onStarted: () -> Unit) = perform(onStarted) { repository.resetPurchased() }

    fun setBudget(cents: Long?, onSaved: () -> Unit) = perform(onSaved) { repository.setBudget(cents) }

    fun adjustQuantity(id: Int, amount: Int) = perform { repository.adjustQuantity(id, amount) }

    fun delete(id: Int, onDeleted: () -> Unit) = perform(onDeleted) {
        recentlyDeleted = repository.delete(id)
    }

    fun restoreDeleted() {
        val item = recentlyDeleted ?: return
        perform(onSuccess = { recentlyDeleted = null }) { repository.restore(item) }
    }

    fun dismissDeleted() {
        if (!busy) recentlyDeleted = null
    }
    fun dismissError() { writeFailed = false }

    private fun perform(onSuccess: () -> Unit = {}, operation: suspend () -> Unit) {
        if (busy) return
        busy = true
        writeFailed = false
        viewModelScope.launch {
            try {
                operation()
                onSuccess() // Navigate only after the database write succeeds.
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                writeFailed = true
            } finally {
                busy = false
            }
        }
    }
}
