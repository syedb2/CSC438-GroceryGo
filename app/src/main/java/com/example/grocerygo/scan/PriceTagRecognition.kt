package com.example.grocerygo.scan

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

internal suspend fun readPriceTag(context: Context, uri: Uri): PriceTag = withContext(Dispatchers.IO) {
    val input = InputImage.fromFilePath(context, uri)
    val client = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    try {
        parsePriceTag(client.process(input).await().text)
    } finally {
        client.close()
    }
}
