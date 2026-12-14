package com.example.grocerygo

import com.example.grocerygo.data.Aisle
import com.example.grocerygo.data.FavoriteGrocery
import com.example.grocerygo.data.favoriteKey
import com.example.grocerygo.scan.ReceiptLine
import com.example.grocerygo.scan.parseReceipt
import com.example.grocerygo.ui.ItemInput
import com.example.grocerygo.ui.toInput
import org.junit.Assert.assertEquals
import org.junit.Test

class ShoppingToolsTest {
    @Test fun suggestsAislesAndPreservesOverrides() {
        assertEquals(Aisle.PRODUCE, Aisle.suggest("Honeycrisp Apples"))
        assertEquals(Aisle.DAIRY, Aisle.suggest("Milk"))
        assertEquals(Aisle.BAKERY, Aisle.suggest("Sourdough bread"))
        assertEquals(Aisle.PANTRY, Aisle.suggest("Rolled Oats"))
        assertEquals(Aisle.FROZEN, Aisle.suggest("Frozen blueberries"))
        assertEquals(Aisle.FROZEN, Aisle.suggest("Vanilla ice cream"))
        assertEquals(Aisle.OTHER, Aisle.suggest("Paper towels"))
        assertEquals("OTHER", ItemInput("Apples", price = "3", aisle = Aisle.OTHER).toItem().aisle)
    }

    @Test fun favoriteDraftUsesEditablePriorPriceAndSingleQuantity() {
        assertEquals("rolled oats", favoriteKey("  ROLLED    Oats   "))
        val draft = FavoriteGrocery("bread", "Bread", 325, "BAKERY").toInput()
        assertEquals(ItemInput("Bread", "1", "3.25", Aisle.BAKERY), draft)
        assertEquals(349L, draft.copy(price = "3.49").toItem().priceCents)
    }

    @Test fun extractsProductsAndExcludesSummaryLinesAndAmbiguousQuantities() {
        val result = parseReceipt(
            """
            OAK MARKET
            BANANAS          1,49
            657812 OAT MILK  $3.29 A
            BREAD            2.99
            2 x YOGURT       5.00
            APPLES 1.50 LB @ 2.99
            COUPON           -0.50
            BREAD DISCOUNT   0.60
            BAG FEE          0.10
            SUB TOTAL        7.77
            YOGURT           1,499
            TAX              0.32
            TOTAL            8.09
            VISA             8.09
            """.trimIndent()
        )
        assertEquals(listOf(ReceiptLine("Bananas", "1.49"), ReceiptLine("Oat milk", "3.29"), ReceiptLine("Bread", "2.99")), result)
    }
}
