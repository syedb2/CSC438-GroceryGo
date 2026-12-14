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
    @Test fun upgradingExistingListKeepsGroceriesAndPersistsBudget() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "budget-migration-test.db"
        context.deleteDatabase(file)
        context.openOrCreateDatabase(file, Context.MODE_PRIVATE, null).use { legacy ->
            legacy.execSQL(
                "CREATE TABLE grocery_items (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "name TEXT NOT NULL, quantity INTEGER NOT NULL, priceCents INTEGER NOT NULL, purchased INTEGER NOT NULL)"
            )
            legacy.execSQL("INSERT INTO grocery_items (name, quantity, priceCents, purchased) VALUES ('Bread', 1, 250, 1)")
            legacy.version = 1
        }
        fun open() = Room.databaseBuilder(context, GroceryDatabase::class.java, file)
            .addMigrations(GroceryDatabase.Migration1To2)
            .build()

        var db = open()
        try {
            val dao = db.groceryDao()
            val existing = dao.getAllItems().first().single()
            assertEquals("Bread", existing.name)
            assertEquals(250L, existing.totalCents)
            assertTrue(existing.purchased)
            assertNull(dao.getBudget().first())
            dao.setBudget(TripBudget(1000))
            db.close()

            db = open()
            val reopened = db.groceryDao()
            assertEquals(1000L, reopened.getBudget().first())
            reopened.setBudget(TripBudget(1500))
            assertEquals(1500L, reopened.getBudget().first())
            reopened.clearBudget()
            assertNull(reopened.getBudget().first())
            assertEquals("Bread", reopened.getAllItems().first().single().name)
        } finally {
            db.close()
            context.deleteDatabase(file)
        }
    }

    @Test fun crudSurvivesDatabaseCloseAndReopen() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val file = "persistence-test.db"
        context.deleteDatabase(file)
        var db = Room.databaseBuilder(context, GroceryDatabase::class.java, file).build()
        try {
            db.groceryDao().insert(GroceryItem(name="Apples", quantity=2, priceCents=125))
            val saved = db.groceryDao().getAllItems().first().single()
            db.groceryDao().setPurchased(saved.id, true)
            assertEquals(1, db.groceryDao().updateDetails(saved.id, saved.name, 3, saved.priceCents))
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
