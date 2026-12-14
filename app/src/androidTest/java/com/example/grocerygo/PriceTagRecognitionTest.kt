package com.example.grocerygo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import androidx.core.content.FileProvider
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.grocerygo.scan.PriceTag
import com.example.grocerygo.scan.readPriceTag
import com.example.grocerygo.scan.readReceipt
import com.example.grocerygo.scan.ReceiptLine
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PriceTagRecognitionTest {
    @Test fun recognizesReceiptColumnsAndSkipsTotals() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directory = File(context.cacheDir, "price-tags").apply { mkdirs() }
        val file = File.createTempFile("receipt-test-", ".jpg", directory)
        val image = Bitmap.createBitmap(1000, 920, Bitmap.Config.ARGB_8888)
        try {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                typeface = Typeface.create("monospace", Typeface.NORMAL)
                textSize = 48f
            }
            val canvas = Canvas(image)
            canvas.drawColor(Color.WHITE)
            canvas.drawText("OAK MARKET", 320f, 125f, paint)
            val rows = listOf(
                "BANANAS" to "1.49", "OAT MILK" to "3.29", "SOURDOUGH" to "2.99",
                "SUBTOTAL" to "7.77", "TAX" to "0.32", "TOTAL" to "8.09", "VISA" to "8.09"
            )
            rows.forEachIndexed { index, (name, price) ->
                val y = 250f + index * 86f
                canvas.drawText(name, 100f, y, paint)
                canvas.drawText(price, 760f, y, paint)
            }
            file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.scan-files", file)
            val expected = listOf(ReceiptLine("Bananas", "1.49"), ReceiptLine("Oat milk", "3.29"),
                ReceiptLine("Sourdough", "2.99"))
            val actual = readReceipt(context, uri)
            if (expected != actual) {
                val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                try {
                    val raw = recognizer.process(InputImage.fromFilePath(context, uri)).await()
                    val lines = raw.textBlocks.flatMap { it.lines }.joinToString { "${it.text} at ${it.boundingBox}" }
                    assertEquals(lines, expected, actual)
                } finally {
                    recognizer.close()
                }
            }
        } finally {
            image.recycle()
            file.delete()
        }
    }

    @Test fun recognizesNameAndPriceFromImage() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val directory = File(context.cacheDir, "price-tags").apply { mkdirs() }
        val file = File.createTempFile("test-label-", ".jpg", directory)
        try {
            val image = Bitmap.createBitmap(900, 460, Bitmap.Config.ARGB_8888)
            try {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.BLACK
                    typeface = Typeface.create("sans-serif", Typeface.BOLD)
                    textSize = 92f
                }
                val canvas = Canvas(image)
                canvas.drawColor(Color.WHITE)
                canvas.drawText("ROLLED OATS", 60f, 155f, paint)
                canvas.drawText("\$4.79", 60f, 340f, paint)
                file.outputStream().use { image.compress(Bitmap.CompressFormat.JPEG, 94, it) }
            } finally {
                image.recycle()
            }
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.scan-files", file)
            assertEquals(PriceTag("ROLLED OATS", "4.79"), readPriceTag(context, uri))
        } finally {
            file.delete()
        }
    }
}
