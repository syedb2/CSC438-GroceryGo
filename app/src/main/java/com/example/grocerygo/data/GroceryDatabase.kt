package com.example.grocerygo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [GroceryItem::class, TripBudget::class, FavoriteGrocery::class, Purchase::class], version = 4, exportSchema = false)
abstract class GroceryDatabase : RoomDatabase() {
    abstract fun groceryDao(): GroceryDao

    companion object {
        val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS trip_budget (cents INTEGER NOT NULL, id INTEGER NOT NULL PRIMARY KEY)")
            }
        }

        val Migration2To3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE grocery_items ADD COLUMN aisle TEXT NOT NULL DEFAULT 'OTHER'")
                db.execSQL("CREATE TABLE IF NOT EXISTS favorite_groceries (normalizedName TEXT NOT NULL PRIMARY KEY, name TEXT NOT NULL, priceCents INTEGER NOT NULL, aisle TEXT NOT NULL)")
                val categories = db.query("SELECT id, name FROM grocery_items").use { rows ->
                    buildList {
                        while (rows.moveToNext()) add(rows.getInt(0) to Aisle.suggest(rows.getString(1)))
                    }
                }
                categories.forEach { (id, aisle) ->
                    db.execSQL("UPDATE grocery_items SET aisle = ? WHERE id = ?", arrayOf<Any>(aisle.name, id))
                }
            }
        }

        val Migration3To4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS purchase_history (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, quantity INTEGER NOT NULL, priceCents INTEGER NOT NULL, aisle TEXT NOT NULL, purchasedAt INTEGER NOT NULL)")
            }
        }

        @Volatile private var instance: GroceryDatabase? = null

        fun getDatabase(context: Context): GroceryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, GroceryDatabase::class.java, "grocerygo.db"
            ).addMigrations(Migration1To2, Migration2To3, Migration3To4).build().also { instance = it }
        }
    }
}
