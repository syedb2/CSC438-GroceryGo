package com.example.grocerygo.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenColors = lightColorScheme(
    primary = Color(0xFF247447), onPrimary = Color.White,
    primaryContainer = Color(0xFFE1F2E5), onPrimaryContainer = Color(0xFF173E25),
    secondary = Color(0xFF45664D), background = Color(0xFFFAFCF9),
    surface = Color.White, onSurface = Color(0xFF20372A),
    surfaceVariant = Color(0xFFEDF4EC), onSurfaceVariant = Color(0xFF49604F)
)

@Composable
fun GroceryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = GreenColors, content = content)
}
