package com.example.grocerygo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.grocerygo.R

@Composable
fun GroceryApp(model: GroceryViewModel) {
    val state by model.uiState.collectAsStateWithLifecycle()
    val nav = rememberNavController()
    Column(Modifier.fillMaxSize()) {
        if (model.writeFailed) {
            Row(Modifier.fillMaxWidth().statusBarsPadding().padding(16.dp)) {
                Text(stringResource(R.string.write_error), Modifier.weight(1f))
                TextButton(onClick = model::dismissError) { Text(stringResource(R.string.dismiss)) }
            }
        }
        NavHost(navController = nav, startDestination = "home", modifier = Modifier.weight(1f)) {
            composable("home") {
                HomeScreen(state, model.busy,
                    onAdd = { scan -> nav.navigate("add?scan=$scan") { launchSingleTop = true } },
                    onDetails = { nav.navigate("details/$it") { launchSingleTop = true } },
                    onPurchased = model::setPurchased, onBudget = model::setBudget,
                    onNextTrip = model::startNextTrip, writeFailed = model.writeFailed,
                    recentlyDeleted = model.recentlyDeleted, onRestoreDeleted = model::restoreDeleted,
                    onDismissDeleted = model::dismissDeleted)
            }
            composable("add?scan={scan}", arguments = listOf(navArgument("scan") {
                type = NavType.BoolType
                defaultValue = false
            })) { entry ->
                AddItemScreen(
                    model.busy,
                    openScanner = entry.arguments?.getBoolean("scan") == true,
                    onBack = { nav.popBackStack() },
                    onSave = { model.save(it) { nav.popBackStack() } }
                )
            }
            composable("details/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val item = state.items.find { it.id == entry.arguments?.getInt("id") }
                DetailsScreen(item, state.loading, state.loadFailed, model.busy,
                    onBack = { nav.popBackStack() },
                    onSave = { input, done -> model.save(input, item, done) },
                    onPurchased = { checked -> item?.let { model.setPurchased(it, checked) } },
                    onAdjustQuantity = { amount -> item?.let { model.adjustQuantity(it.id, amount) } },
                    onDelete = { item?.let { model.delete(it.id) { nav.popBackStack() } } })
            }
        }
        BackHandler(enabled = model.busy) {}
    }
}
