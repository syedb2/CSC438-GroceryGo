package com.example.grocerygo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [GroceryItem::class, TripBudget::class], version = 2, exportSchema = false)
abstract class GroceryDatabase : RoomDatabase() {
    abstract fun groceryDao(): GroceryDao

    companion object {
        val Migration1To2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS trip_budget (cents INTEGER NOT NULL, id INTEGER NOT NULL PRIMARY KEY)")
            }
        }

        @Volatile private var instance: GroceryDatabase? = null

        fun getDatabase(context: Context): GroceryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, GroceryDatabase::class.java, "grocerygo.db"
            ).addMigrations(Migration1To2).build().also { instance = it }
        }
    }
}
