package com.example.grocerygo.scan

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlin.math.abs

internal suspend fun readPriceTag(context: Context, uri: Uri): PriceTag =
    parsePriceTag(recognizeText(context, uri).text)

internal suspend fun readReceipt(context: Context, uri: Uri): List<ReceiptLine> =
    parseReceipt(receiptRows(recognizeText(context, uri)))

private suspend fun recognizeText(context: Context, uri: Uri): Text = withContext(Dispatchers.IO) {
    val input = InputImage.fromFilePath(context, uri)
    val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    try {
        client.process(input).await()
    } finally {
        client.close()
    }
}

private fun receiptRows(text: Text): String {
    val lines = text.textBlocks.flatMap { it.lines }.mapNotNull { line ->
        line.boundingBox?.let { bounds -> ReceiptTextSpan(line.text, bounds.left, bounds.exactCenterY(), bounds.height()) }
    }.sortedBy { it.centerY }
    if (lines.isEmpty()) return text.text

    val rows = mutableListOf<MutableList<ReceiptTextSpan>>()
    for (line in lines) {
        val current = rows.lastOrNull()
        val anchor = current?.first()
        // OCR often puts a right-aligned price in its own block. Only join spans on the same row.
        if (anchor != null && abs(anchor.centerY - line.centerY) < minOf(anchor.height, line.height) * 0.45f) {
            current.add(line)
        } else {
            rows.add(mutableListOf(line))
        }
    }
    return rows.joinToString("\n") { row -> row.sortedBy { it.left }.joinToString(" ") { it.text } }
}

private data class ReceiptTextSpan(val text: String, val left: Int, val centerY: Float, val height: Int)
