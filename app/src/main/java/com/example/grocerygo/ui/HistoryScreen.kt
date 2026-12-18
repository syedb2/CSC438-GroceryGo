package com.example.grocerygo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(state: GroceryUiState, busy: Boolean, onBack: () -> Unit, onAddAgain: (ItemInput) -> Unit) {
    val current = state.items.filter { it.purchased }
    Scaffold(topBar = {
        TopAppBar(title = { Text("Purchase history") },
            navigationIcon = { TextButton(onClick = onBack) { Text("Back") } })
    }) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Add groceries from previous trips to your current list.",
                    style = MaterialTheme.typography.bodyMedium)
            }
            if (current.isNotEmpty()) {
                item { Text("Current trip", style = MaterialTheme.typography.titleLarge) }
                items(current, key = { "current-${it.id}" }) { item ->
                    HistoryCard(item.name, item.quantity, item.totalCents, "Purchased this trip", busy) {
                        onAddAgain(item.toInput())
                    }
                }
            }
            item { Text("Previous trips", style = MaterialTheme.typography.titleLarge) }
            if (state.history.isEmpty()) item {
                Text("Complete a trip using Next trip to save its purchased groceries here.")
            }
            items(state.history, key = { it.id }) { purchase ->
                val date = DateFormat.getDateInstance().format(Date(purchase.purchasedAt))
                HistoryCard(purchase.name, purchase.quantity, purchase.totalCents, date, busy) {
                    onAddAgain(purchase.toGrocery().toInput())
                }
            }
        }
    }
}

@Composable
private fun HistoryCard(name: String, quantity: Int, total: Long, date: String, busy: Boolean, add: () -> Unit) {
    OutlinedCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(name, style = MaterialTheme.typography.titleMedium)
                Text("Qty $quantity  •  ${money(total)}", style = MaterialTheme.typography.bodyMedium)
                Text(date, style = MaterialTheme.typography.bodySmall)
            }
            FilledTonalButton(onClick = add, enabled = !busy) { Text("Add again") }
        }
    }
}
