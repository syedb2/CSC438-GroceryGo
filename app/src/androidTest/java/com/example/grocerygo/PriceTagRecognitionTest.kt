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
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PriceTagRecognitionTest {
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
