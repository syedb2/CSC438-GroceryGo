package com.example.grocerygo.ui

import com.example.grocerygo.data.Aisle
import com.example.grocerygo.data.FavoriteGrocery
import com.example.grocerygo.data.GroceryItem
import com.example.grocerygo.data.MAX_GROCERY_QUANTITY
import com.example.grocerygo.data.MIN_GROCERY_QUANTITY
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

data class ItemInput(val name: String = "", val quantity: String = "1", val price: String = "", val aisle: Aisle? = null) {
    val suggestedAisle: Aisle get() = aisle ?: Aisle.suggest(name)
    val nameValid: Boolean get() = name.trim().length in 1..80
    val quantityValid: Boolean get() = quantity.trim().toIntOrNull() in MIN_GROCERY_QUANTITY..MAX_GROCERY_QUANTITY
    val priceValid: Boolean get() = priceToCents(price) != null
    val isValid: Boolean get() = nameValid && quantityValid && priceValid

    fun toItem(id: Int = 0, purchased: Boolean = false) = GroceryItem(
        id, name.trim(), quantity.trim().toInt(), priceToCents(price)!!, purchased, suggestedAisle.name
    )
}

fun GroceryItem.toInput() = ItemInput(name, quantity.toString(), dollarInputValue(priceCents), Aisle.fromKey(aisle))

fun FavoriteGrocery.toInput() = ItemInput(
    name = name, price = dollarInputValue(priceCents), aisle = Aisle.fromKey(aisle)
)

internal fun dollarInputValue(cents: Long): String = BigDecimal.valueOf(cents, 2).toPlainString()

private val dollarInput = Regex("(?:[0-9]{1,6}(?:\\.[0-9]{0,2})?|\\.[0-9]{1,2})")

fun priceToCents(value: String): Long? {
    // Accept dollars with up to two decimal places, including a free item.
    val dollars = value.trim()
    if (!dollarInput.matches(dollars)) return null
    return dollars.toBigDecimalOrNull()?.movePointRight(2)?.longValueExact()
}

fun money(cents: Long): String = NumberFormat.getCurrencyInstance(Locale.US)
    .format(BigDecimal.valueOf(cents, 2))
