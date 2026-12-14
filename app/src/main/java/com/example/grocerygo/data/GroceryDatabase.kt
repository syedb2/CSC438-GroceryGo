package com.example.grocerygo.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [GroceryItem::class], version = 1, exportSchema = false)
abstract class GroceryDatabase : RoomDatabase() {
    abstract fun groceryDao(): GroceryDao

    companion object {
        @Volatile private var instance: GroceryDatabase? = null

        fun getDatabase(context: Context): GroceryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, GroceryDatabase::class.java, "grocerygo.db"
            ).build().also { instance = it }
        }
    }
}
