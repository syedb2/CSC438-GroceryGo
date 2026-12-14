package com.example.grocerygo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GreenColors = lightColorScheme(
    primary = Color(0xFF19583B), onPrimary = Color.White,
    primaryContainer = Color(0xFFDFF3DF), onPrimaryContainer = Color(0xFF173E25),
    secondary = Color(0xFF45664D),
    secondaryContainer = Color(0xFFDCEBCC), onSecondaryContainer = Color(0xFF25402A),
    background = Color(0xFFF6F8F0),
    surface = Color.White, onSurface = Color(0xFF20372A),
    surfaceVariant = Color(0xFFEAF2E5), onSurfaceVariant = Color(0xFF44594B),
    outline = Color(0xFF738476), outlineVariant = Color(0xFFD6DFD4)
)

private val NightGreenColors = darkColorScheme(
    primary = Color(0xFFA8DDB7), onPrimary = Color(0xFF0E3823),
    primaryContainer = Color(0xFF244C35), onPrimaryContainer = Color(0xFFDCF4E1),
    secondary = Color(0xFFBCD7B4), onSecondary = Color(0xFF213B25),
    secondaryContainer = Color(0xFF314F34), onSecondaryContainer = Color(0xFFE0F0D9),
    background = Color(0xFF141B16), onBackground = Color(0xFFE4EBE2),
    surface = Color(0xFF1C2520), onSurface = Color(0xFFE4EBE2),
    surfaceVariant = Color(0xFF263930), onSurfaceVariant = Color(0xFFC0CEC3),
    surfaceContainerHigh = Color(0xFF27332C), surfaceTint = Color(0xFFA8DDB7),
    outline = Color(0xFF8A9B8F), outlineVariant = Color(0xFF3D5044)
)

@Composable
fun GroceryTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) NightGreenColors else GreenColors, content = content)
}
