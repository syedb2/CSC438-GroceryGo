package com.example.grocerygo.ui

import com.example.grocerygo.data.GroceryItem
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

data class ItemInput(val name: String = "", val quantity: String = "1", val price: String = "") {
    val nameValid: Boolean get() = name.trim().length in 1..80
    val quantityValid: Boolean get() = quantity.toIntOrNull() in 1..9999
    val priceValid: Boolean get() = priceToCents(price) != null
    val isValid: Boolean get() = nameValid && quantityValid && priceValid

    fun toItem(id: Int = 0, purchased: Boolean = false) = GroceryItem(
        id, name.trim(), quantity.toInt(), priceToCents(price)!!, purchased
    )
}

fun GroceryItem.toInput() = ItemInput(name, quantity.toString(), BigDecimal.valueOf(priceCents, 2).toPlainString())

fun priceToCents(value: String): Long? {
    // Accept dollars with up to two decimal places, including a free item.
    if (!Regex("[0-9]{1,6}(\\.[0-9]{1,2})?").matches(value)) return null
    return value.toBigDecimalOrNull()?.movePointRight(2)?.longValueExact()
}

fun money(cents: Long): String = NumberFormat.getCurrencyInstance(Locale.US)
    .format(BigDecimal.valueOf(cents, 2))
