package com.example.grocerygo

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.grocerygo.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomPersistenceTest {
    @Test fun crudSurvivesDatabaseCloseAndReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "persistence-test.db"
        context.deleteDatabase(file)
        var db = Room.databaseBuilder(context, GroceryDatabase::class.java, file).build()
        try {
            db.groceryDao().insert(GroceryItem(name="Apples", quantity=2, priceCents=125))
            val saved = db.groceryDao().getAllItems().first().single()
            db.groceryDao().update(saved.copy(quantity=3))
            db.groceryDao().setPurchased(saved.id, true)
            db.close()
            db = Room.databaseBuilder(context, GroceryDatabase::class.java, file).build()
            val reopened = db.groceryDao().getAllItems().first().single()
            assertEquals("Apples", reopened.name)
            assertEquals(3, reopened.quantity)
            assertEquals(375L, reopened.totalCents)
            assertTrue(reopened.purchased)
            db.groceryDao().delete(reopened)
            assertTrue(db.groceryDao().getAllItems().first().isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(file)
        }
    }
}
