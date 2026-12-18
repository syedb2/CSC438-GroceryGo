package com.example.grocerygo.ui

import android.net.Uri
import androidx.activity.compose.BackHandler
import com.example.grocerygo.data.favoriteKey
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.listSaver
import com.example.grocerygo.data.Aisle
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.grocerygo.R

@Composable
fun GroceryApp(model: GroceryViewModel, onAccount: () -> Unit = {}) {
    var repurchase by rememberSaveable(stateSaver = listSaver<ItemInput, String>(
        save = { listOf(it.name, it.quantity, it.price, it.suggestedAisle.name) },
        restore = { ItemInput(it[0], it[1], it[2], Aisle.fromKey(it[3])) }
    )) { mutableStateOf(ItemInput()) }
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
                    onFavorite = { favorite ->
                        nav.navigate("add?favorite=${Uri.encode(favorite.normalizedName)}") { launchSingleTop = true }
                    },
                    onRemoveFavorite = model::removeFavorite,
                    onReceipt = { nav.navigate("receipt") { launchSingleTop = true } },
                    onHistory = { nav.navigate("history") { launchSingleTop = true } },
                    onAccount = onAccount,
                    onDetails = { nav.navigate("details/$it") { launchSingleTop = true } },
                    onPurchased = model::setPurchased, onBudget = model::setBudget,
                    onNextTrip = model::startNextTrip, writeFailed = model.writeFailed,
                    recentlyDeleted = model.recentlyDeleted, onRestoreDeleted = model::restoreDeleted,
                    onDismissDeleted = model::dismissDeleted)
            }
            composable("add?scan={scan}&favorite={favorite}", arguments = listOf(
                navArgument("scan") {
                    type = NavType.BoolType
                    defaultValue = false
                },
                navArgument("favorite") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )) { entry ->
                val favorite = entry.arguments?.getString("favorite")
                if (favorite == null || !state.loading) {
                    val initial = state.favorites.firstOrNull { it.normalizedName == favorite }?.toInput() ?: ItemInput()
                    AddItemScreen(
                        model.busy,
                        initial = initial,
                        openScanner = entry.arguments?.getBoolean("scan") == true,
                        onBack = { nav.popBackStack() },
                        onSave = { model.save(it) { nav.popBackStack() } }
                    )
                } else {
                    CircularProgressIndicator(Modifier.padding(20.dp))
                }
            }
            composable("history") {
                HistoryScreen(state, model.busy, onBack = { nav.popBackStack() }, onAddAgain = {
                    repurchase = it
                    nav.navigate("repurchase")
                })
            }
            composable("repurchase") {
                AddItemScreen(model.busy, initial = repurchase, openScanner = false,
                    onBack = { nav.popBackStack() },
                    onSave = { model.save(it) { nav.popBackStack() } })
            }
            composable("receipt") {
                ReceiptScreen(model.busy, onBack = { nav.popBackStack() },
                    onImport = { model.importItems(it) { nav.popBackStack() } })
            }
            composable("details/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val item = state.items.find { it.id == entry.arguments?.getInt("id") }
                DetailsScreen(item, state.loading, state.loadFailed, model.busy,
                    onBack = { nav.popBackStack() },
                    onSave = { input, done -> model.save(input, item, done) },
                    onPurchased = { checked -> item?.let { model.setPurchased(it, checked) } },
                    onAdjustQuantity = { amount -> item?.let { model.adjustQuantity(it.id, amount) } },
                    starred = item != null && state.favorites.any { it.normalizedName == favoriteKey(item.name) },
                    onFavorite = { starred -> item?.let { model.setFavorite(it, starred) } },
                    onDelete = { item?.let { model.delete(it.id) { nav.popBackStack() } } })
            }
        }
        BackHandler(enabled = model.busy) {}
    }
}
