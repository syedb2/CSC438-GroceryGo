package com.example.grocerygo

import android.app.Application
import com.example.grocerygo.data.GroceryDatabase
import com.example.grocerygo.data.OfflineGroceryRepository

class GroceryApplication : Application() {
    val repository by lazy {
        OfflineGroceryRepository(GroceryDatabase.getDatabase(this).groceryDao())
    }
}
