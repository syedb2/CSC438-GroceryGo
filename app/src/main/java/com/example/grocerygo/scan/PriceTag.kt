package com.example.grocerygo.scan

import com.example.grocerygo.ui.dollarInputValue
import com.example.grocerygo.ui.priceToCents
import java.util.Locale

internal data class PriceTag(val name: String?, val price: String?)

private val taggedPrice = Regex("""\$\s*([0-9]{1,6}(?:\s*\.\s*[0-9]{2})?)(?![\d.,])""")
private val barePrice = Regex("""^([0-9]{1,6}\s*\.\s*[0-9]{2})\s*(?:ea\.?|each)?$""", RegexOption.IGNORE_CASE)
private val multiBuy = Regex("""\b[1-9][0-9]*\s*(?:/|for\b)\s*\$?\s*[0-9]""", RegexOption.IGNORE_CASE)
private val bulkUnit = Regex("""(?:/|per\s+)(?:\s*)(?:lb|kg|oz)\b""", RegexOption.IGNORE_CASE)
private val suffix = Regex("""[\s:\-–]+$""")
private val genericLabels = setOf("sale", "special", "price", "regular price", "unit price", "fresh", "each", "save")

internal fun parsePriceTag(text: String): PriceTag {
    val lines = text.lineSequence().map(String::trim).filter(String::isNotEmpty).toList()
    val marked = lines.flatMap { taggedPrice.findAll(it).toList() }
    val candidates = if (marked.isNotEmpty()) marked else lines.mapNotNull(barePrice::matchEntire)
    val prices = candidates.mapNotNull { priceToCents(it.groupValues[1].filterNot(Char::isWhitespace)) }.distinct()
    val unitPrice = prices.singleOrNull()?.takeUnless { multiBuy.containsMatchIn(text) || bulkUnit.containsMatchIn(text) }

    val name = lines.asSequence().map { line ->
        val money = taggedPrice.find(line)
        if (money == null) line else line.substring(0, money.range.first).replace(suffix, "")
    }.firstOrNull { line ->
        line.length in 2..80 && line.any(Char::isLetter) &&
            line.lowercase(Locale.US) !in genericLabels && barePrice.matchEntire(line) == null &&
            !multiBuy.containsMatchIn(line)
    }
    return PriceTag(name, unitPrice?.let(::dollarInputValue))
}
