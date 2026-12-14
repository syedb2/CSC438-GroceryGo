package com.example.grocerygo.data

import java.util.Locale

enum class Aisle {
    PRODUCE, DAIRY, BAKERY, PANTRY, FROZEN, OTHER;

    companion object {
        private val keywords = mapOf(
            FROZEN to "frozen popsicle popsicles",
            PRODUCE to "apple apples banana bananas avocado avocados berry berries blueberry blueberries strawberries carrots carrot celery lettuce tomato tomatoes onion onions potato potatoes spinach broccoli lemons lemon oranges orange cucumber cucumbers pepper peppers",
            DAIRY to "milk eggs egg cheese yogurt yoghurt butter cream kefir mozzarella cheddar",
            BAKERY to "bread sourdough baguette rolls bagel bagels croissant croissants buns tortillas",
            PANTRY to "rice pasta oil flour sugar beans cereal oats oatmeal salt crackers coffee tea salsa honey spices canned sauce tuna"
        ).mapValues { (_, words) -> words.split(' ').toSet() }

        private val word = Regex("[a-z]+")
        private val frozenDessert = Regex("\\b(?:ice cream|gelato|sorbet)\\b")

        fun fromKey(key: String): Aisle = entries.firstOrNull { it.name == key } ?: OTHER

        fun suggest(name: String): Aisle {
            val normalized = name.lowercase(Locale.ROOT)
            if (frozenDessert.containsMatchIn(normalized)) return FROZEN
            val tokens = word.findAll(normalized).map { it.value }.toSet()
            return keywords.entries.firstOrNull { (_, matches) -> tokens.any { it in matches } }?.key ?: OTHER
        }
    }
}
