package com.example.grocerygo.scan

import java.util.Locale

internal data class ReceiptLine(val name: String, val price: String)

private val pricedLine = Regex("""^(.+?)(?:\s+|\s*\$\s*)(\d{1,6}[.,]\d{2})\s*(?:[A-FNX*])?$""", RegexOption.IGNORE_CASE)
private val nonItem = Regex(
    """^(?:(?:sub\s*total|grand total|store total|item total|total|sales tax|state tax|tax(?:able)?|""" +
        """discount|coupon|savings?|you saved|cash|change|credit|debit|visa|mastercard|amex|tender|""" +
        """balance|amount|payment|thank you|rounding|rewards?|loyalty|fee|deposit|bag fee|tip|refund)\b)""",
    RegexOption.IGNORE_CASE
)
private val adjustment = Regex("""\b(?:discount|coupon|savings?|refund|store credit)\b""", RegexOption.IGNORE_CASE)
private val multiBuy = Regex("""(?:^\d+\s*[x×]\s*|\b\d+\s*@\s*|\b(?:lb|lbs|kg)\s*[@x×])""", RegexOption.IGNORE_CASE)
private val leadingSku = Regex("""^\d{5,14}\s+""")

internal fun parseReceipt(text: String): List<ReceiptLine> = text.lineSequence()
    .map { it.replace('\u00A0', ' ').trim() }
    .mapNotNull { row ->
        val match = pricedLine.matchEntire(row) ?: return@mapNotNull null
        val name = match.groupValues[1].trimEnd(' ', ':', '.', '$').replace(leadingSku, "")
        if (name.length !in 2..80 || name.none(Char::isLetter) ||
            nonItem.containsMatchIn(name) || adjustment.containsMatchIn(name) ||
            multiBuy.containsMatchIn(name) || name.endsWith('-')
        ) return@mapNotNull null
        val readable = if (name == name.uppercase(Locale.ROOT)) {
            name.lowercase(Locale.ROOT).replaceFirstChar { it.titlecase(Locale.ROOT) }
        } else name
        // OCR can read a printed decimal point as a comma. Require exactly two cents digits.
        ReceiptLine(readable, match.groupValues[2].replace(',', '.'))
    }
    .take(60)
    .toList()
