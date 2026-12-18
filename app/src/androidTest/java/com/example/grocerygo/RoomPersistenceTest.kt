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
    @Test fun completedTripsArchivePurchasedItemsAndCanBeReused() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, GroceryDatabase::class.java).build()
        try {
            val repo = OfflineGroceryRepository(db.groceryDao())
            repo.insert(GroceryItem(name = "Milk", quantity = 2, priceCents = 325, purchased = true, aisle = "DAIRY"))
            repo.insert(GroceryItem(name = "Bread", quantity = 1, priceCents = 250))
            repo.resetPurchased()
            val saved = repo.getHistory().first().single()
            assertEquals("Milk", saved.name)
            assertEquals(650L, saved.totalCents)
            assertTrue(repo.getAllItems().first().none { it.purchased })
            repo.resetPurchased()
            assertEquals(1, repo.getHistory().first().size)
            repo.insert(saved.toGrocery())
            assertEquals(2, repo.getAllItems().first().count { it.name == "Milk" })
        } finally {
            db.close()
        }
    }

    @Test fun favoritesPersistAfterRemovalAndBatchImportRefreshesThePrice() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, GroceryDatabase::class.java).build()
        try {
            val repo = OfflineGroceryRepository(db.groceryDao())
            val milk = GroceryItem(name = "Milk", quantity = 2, priceCents = 325, aisle = "DAIRY")
            repo.insert(milk)
            val saved = repo.getAllItems().first().single()
            repo.setFavorite(saved, true)
            repo.delete(saved.id)
            assertEquals(325L, repo.getFavorites().first().single().priceCents)
            repo.insertAll(listOf(milk.copy(name = "milk", priceCents = 349), GroceryItem(
                name = "Bread", quantity = 1, priceCents = 299, aisle = "BAKERY"
            )))
            assertEquals(997L, repo.getAllItems().first().sumOf { it.totalCents })
            assertEquals(349L, repo.getFavorites().first().single().priceCents)
            assertEquals("DAIRY", repo.getFavorites().first().single().aisle)
        } finally {
            db.close()
        }
    }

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
            .addMigrations(GroceryDatabase.Migration1To2, GroceryDatabase.Migration2To3, GroceryDatabase.Migration3To4)
            .build()

        var db = open()
        try {
            val dao = db.groceryDao()
            val existing = dao.getAllItems().first().single()
            assertEquals("Bread", existing.name)
            assertEquals("BAKERY", existing.aisle)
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
            assertEquals(1, db.groceryDao().updateDetails(saved.id, saved.name, 3, saved.priceCents, saved.aisle))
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
