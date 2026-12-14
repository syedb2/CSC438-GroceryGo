package com.example.grocerygo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.GroceryItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(state: GroceryUiState, busy: Boolean, onAdd: () -> Unit,
               onDetails: (Int) -> Unit, onPurchased: (GroceryItem, Boolean) -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) }) },
        bottomBar = {
            Surface(shadowElevation = 3.dp) {
                Button(onClick = onAdd, enabled = !busy,
                    modifier = Modifier.navigationBarsPadding().padding(16.dp).fillMaxWidth().heightIn(min = 52.dp)) {
                    Text(stringResource(R.string.add_item))
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 24.dp)) {
                Column(Modifier.padding(20.dp)) {
                    Text(stringResource(R.string.total_cost), style = MaterialTheme.typography.titleMedium)
                    Text(money(state.totalCents), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.includes_purchased), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.my_list), style = MaterialTheme.typography.titleLarge)
                Text(stringResource(R.string.purchased_count, state.purchasedCount, state.items.size),
                    style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            when {
                state.loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                state.loadFailed -> Text(stringResource(R.string.load_error))
                state.items.isEmpty() -> Column(Modifier.padding(vertical = 44.dp)) {
                    Text(stringResource(R.string.empty_title), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.empty_hint), modifier = Modifier.padding(top = 8.dp))
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    items(state.items, key = { it.id }) { item ->
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                val purchasedLabel = stringResource(R.string.purchased_item, item.name)
                                Checkbox(checked = item.purchased, enabled = !busy,
                                    onCheckedChange = { onPurchased(item, it) },
                                    modifier = Modifier.semantics { contentDescription = purchasedLabel })
                                Column(Modifier.weight(1f).clickable(enabled = !busy) { onDetails(item.id) }.padding(8.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleMedium,
                                        textDecoration = if (item.purchased) TextDecoration.LineThrough else TextDecoration.None)
                                    Text(stringResource(R.string.item_summary, item.quantity, money(item.priceCents)),
                                        style = MaterialTheme.typography.bodyMedium)
                                    if (item.purchased) Text(stringResource(R.string.purchased),
                                        color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
                                }
                                Text(money(item.totalCents), fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(end = 8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun GroceryHomePreview() {
    GroceryTheme {
        HomeScreen(GroceryUiState(items = listOf(GroceryItem(name = "Milk", quantity = 2, priceCents = 325)), loading = false),
            busy = false, onAdd = {}, onDetails = {}, onPurchased = { _, _ -> })
    }
}
