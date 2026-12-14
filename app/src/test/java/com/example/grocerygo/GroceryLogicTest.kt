package com.example.grocerygo

import com.example.grocerygo.data.GroceryItem
import com.example.grocerygo.ui.*
import org.junit.Assert.*
import org.junit.Test

class GroceryLogicTest {
    @Test fun moneyUsesExactCents() {
        assertEquals(10L, priceToCents("0.10"))
        assertEquals(325L, priceToCents("3.25"))
        assertEquals(50L, priceToCents(" .50 "))
        assertEquals(500L, priceToCents("5."))
        assertEquals(0L, priceToCents("0"))
        assertEquals("$0.30", money(30))
    }
    @Test fun invalidPricesAreRejected() {
        listOf("", ".", "-1", "NaN", "1.234", "1000000", "abc", "1e3").forEach { assertNull(priceToCents(it)) }
    }
    @Test fun validatesNameAndQuantity() {
        assertTrue(ItemInput(" Milk ", "2", "3.00").isValid)
        assertEquals("Milk", ItemInput(" Milk ", "2", "3.00").toItem().name)
        assertFalse(ItemInput(" ", "2", "3").isValid)
        listOf("0", "-1", "1.5", "10000", "no").forEach { assertFalse(ItemInput("Milk", it, "3").isValid) }
    }
    @Test fun totalsIncludePurchasedItemsAndQuantities() {
        val state = GroceryUiState(listOf(GroceryItem(name="Milk", quantity=2, priceCents=325),
            GroceryItem(name="Bread", quantity=1, priceCents=250, purchased=true)), loading=false)
        assertEquals(900L, state.totalCents)
        assertEquals(1, state.purchasedCount)
        assertEquals(650L, state.toBuyCents)
        assertEquals(0L, GroceryUiState().toBuyCents)
        assertEquals(0L, GroceryUiState().totalCents)
    }
    @Test fun editingPreservesIdentityAndPurchasedState() {
        val item = ItemInput("Milk", "3", "2.50").toItem(7, true)
        assertEquals(7, item.id)
        assertTrue(item.purchased)
        assertEquals(750L, item.totalCents)
        assertEquals("2.50", item.toInput().price)
    }
}
