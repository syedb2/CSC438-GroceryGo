package com.example.grocerygo.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.Aisle
import com.example.grocerygo.data.GroceryItem
import com.example.grocerygo.data.MAX_GROCERY_QUANTITY
import com.example.grocerygo.data.MIN_GROCERY_QUANTITY

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemPage(title: String, busy: Boolean, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = {
        TopAppBar(title = { Text(title) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            navigationIcon = {
            TextButton(onClick = onBack, enabled = !busy) { Text(stringResource(R.string.back)) }
        })
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).imePadding()
            .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
    }
}

@Composable
fun AddItemScreen(
    busy: Boolean, initial: ItemInput, openScanner: Boolean,
    onBack: () -> Unit, onSave: (ItemInput) -> Unit
) {
    ItemPage(stringResource(R.string.add_item), busy, onBack) {
        Text(stringResource(R.string.add_hint), color = MaterialTheme.colorScheme.onSurfaceVariant)
        ItemForm(initial = initial, busy = busy, saveLabel = stringResource(R.string.save_item), allowScan = true, openScanner = openScanner, onSave = onSave)
    }
}

@Composable
fun DetailsScreen(item: GroceryItem?, loading: Boolean, loadFailed: Boolean, busy: Boolean, onBack: () -> Unit,
                  onSave: (ItemInput, () -> Unit) -> Unit, onPurchased: (Boolean) -> Unit,
                  onAdjustQuantity: (Int) -> Unit, starred: Boolean, onFavorite: (Boolean) -> Unit,
                  onDelete: () -> Unit) {
    var editing by rememberSaveable(item?.id) { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = editing && !busy) { editing = false }
    ItemPage(stringResource(R.string.item_details), busy, { if (editing) editing = false else onBack() }) {
        if (loading) CircularProgressIndicator()
        else if (loadFailed) Text(stringResource(R.string.load_error))
        else if (item == null) Text(stringResource(R.string.not_found))
        else if (editing) {
            Text(stringResource(R.string.edit_item), style = MaterialTheme.typography.titleLarge)
            ItemForm(initial = item.toInput(), busy = busy, saveLabel = stringResource(R.string.save_changes),
                onSave = { onSave(it) { editing = false } })
            OutlinedButton(onClick = { editing = false }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.cancel))
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.headlineMedium)
                            Text(stringResource(Aisle.fromKey(item.aisle).label), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        val favoriteLabel = stringResource(if (starred) R.string.unstar_item else R.string.star_item)
                        IconToggleButton(checked = starred, onCheckedChange = onFavorite, enabled = !busy,
                            modifier = Modifier.semantics { contentDescription = favoriteLabel }) {
                            Text(if (starred) "★" else "☆", modifier = Modifier.clearAndSetSemantics {},
                                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                    HorizontalDivider()
                    QuantityStepper(item.quantity, busy, onAdjustQuantity)
                    DetailRow(stringResource(R.string.unit_price), money(item.priceCents))
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Text(stringResource(R.string.line_total))
                    Text(money(item.totalCents), style = MaterialTheme.typography.headlineMedium)
                }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.purchased), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Switch(checked = item.purchased, onCheckedChange = onPurchased, enabled = !busy,
                    modifier = Modifier.testTag("item-purchased"))
            }
            Button(onClick = { editing = true }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(stringResource(R.string.edit_item))
            }
            OutlinedButton(onClick = { showDelete = true }, enabled = !busy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)) {
                Text(stringResource(R.string.delete_item))
            }
        }
    }
    if (showDelete && item != null) AlertDialog(
        onDismissRequest = { showDelete = false },
        title = { Text(stringResource(R.string.delete_title)) },
        text = { Text(stringResource(R.string.delete_message, item.name)) },
        confirmButton = { TextButton(onClick = { showDelete = false; onDelete() }, enabled = !busy) {
            Text(stringResource(R.string.delete_confirm))
        } },
        dismissButton = { TextButton(onClick = { showDelete = false }) { Text(stringResource(R.string.cancel)) } }
    )
}

@Composable
private fun QuantityStepper(quantity: Int, busy: Boolean, onAdjust: (Int) -> Unit) {
    val decrease = stringResource(R.string.decrease_quantity)
    val increase = stringResource(R.string.increase_quantity)
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.quantity),
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FilledTonalIconButton(
            onClick = { onAdjust(-1) },
            enabled = !busy && quantity > MIN_GROCERY_QUANTITY,
            modifier = Modifier.semantics { contentDescription = decrease }
        ) { Text("−", modifier = Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge) }
        Text(
            quantity.toString(),
            modifier = Modifier.padding(horizontal = 10.dp),
            style = MaterialTheme.typography.titleMedium
        )
        FilledTonalIconButton(
            onClick = { onAdjust(1) },
            enabled = !busy && quantity < MAX_GROCERY_QUANTITY,
            modifier = Modifier.semantics { contentDescription = increase }
        ) { Text("+", modifier = Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.titleLarge) }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
