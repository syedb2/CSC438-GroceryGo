package com.example.grocerygo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.grocerygo.ui.GroceryApp
import com.example.grocerygo.ui.GroceryTheme
import com.example.grocerygo.ui.GroceryViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as GroceryApplication).repository
        setContent {
            GroceryTheme {
                val model: GroceryViewModel = viewModel(factory = viewModelFactory {
                    initializer { GroceryViewModel(repository) }
                })
                GroceryApp(model)
            }
        }
    }
}
