package com.example.grocerygo.ui

import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.Aisle
import com.example.grocerygo.data.FavoriteGrocery
import com.example.grocerygo.data.GroceryItem
import java.util.Locale

private enum class GroceryFilter(@param:StringRes val label: Int) {
    All(R.string.filter_all),
    ToBuy(R.string.filter_to_buy),
    Purchased(R.string.purchased)
}

private enum class GrocerySort(@param:StringRes val label: Int) {
    Newest(R.string.sort_newest),
    Name(R.string.sort_name),
    Cost(R.string.sort_cost);

    fun apply(items: List<GroceryItem>): List<GroceryItem> = when (this) {
        Newest -> items
        Name -> items.sortedBy { it.name.lowercase(Locale.ROOT) }
        Cost -> items.sortedByDescending { it.totalCents }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: GroceryUiState,
    busy: Boolean,
    onAdd: (Boolean) -> Unit,
    onDetails: (Int) -> Unit,
    onFavorite: (FavoriteGrocery) -> Unit = {},
    onReceipt: () -> Unit = {},
    onHistory: () -> Unit = {},
    onAccount: () -> Unit = {},
    onRemoveFavorite: (String) -> Unit = {},
    onPurchased: (GroceryItem, Boolean) -> Unit,
    onBudget: (Long?, () -> Unit) -> Unit,
    onNextTrip: (() -> Unit) -> Unit,
    writeFailed: Boolean = false,
    recentlyDeleted: GroceryItem? = null,
    onRestoreDeleted: () -> Unit,
    onDismissDeleted: () -> Unit
) {
    var editingBudget by rememberSaveable { mutableStateOf(false) }
    var confirmingNextTrip by rememberSaveable { mutableStateOf(false) }
    var showFavorites by rememberSaveable { mutableStateOf(false) }
    var groupAisles by rememberSaveable { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }
    var sort by rememberSaveable { mutableStateOf(GrocerySort.Newest) }
    var search by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val resources = LocalResources.current
    var filter by rememberSaveable { mutableStateOf(GroceryFilter.All) }
    val activeFilter = if (state.items.isEmpty()) GroceryFilter.All else filter
    val filteredItems = when (activeFilter) {
        GroceryFilter.All -> state.items
        GroceryFilter.ToBuy -> state.items.filterNot { it.purchased }
        GroceryFilter.Purchased -> state.items.filter { it.purchased }
    }
    val visibleItems = sort.apply(filteredItems.filter { it.name.contains(search.trim(), ignoreCase = true) })
    val colors = MaterialTheme.colorScheme

    fun openAdd(scan: Boolean) {
        filter = GroceryFilter.All
        search = ""
        onAdd(scan)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Image(painterResource(R.drawable.ic_grocery), contentDescription = null, Modifier.size(30.dp))
                        Text(stringResource(R.string.app_name), fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    TextButton(onClick = { editingBudget = true }, enabled = !busy && !state.loading && !state.loadFailed) {
                        Text(stringResource(R.string.budget))
                    }
                    TextButton(enabled = state.items.isNotEmpty(), onClick = {
                        val listText = buildString {
                            appendLine(resources.getString(R.string.my_list))
                            state.items.forEach { item ->
                                val mark = if (item.purchased) "✓" else "•"
                                appendLine(resources.getString(R.string.share_line, mark, item.name, item.quantity, money(item.totalCents)))
                            }
                            append(resources.getString(R.string.share_total, money(state.totalCents)))
                        }
                        val share = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, listText)
                        context.startActivity(Intent.createChooser(share, resources.getString(R.string.share_title)))
                    }) {
                        Text(stringResource(R.string.share_list))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background)
            )
        },
        bottomBar = {
            Surface(color = colors.surface, shadowElevation = 4.dp) {
                Column(Modifier.navigationBarsPadding()) {
                    recentlyDeleted?.let {
                        RecentlyDeletedNotice(it.name, busy, onRestoreDeleted, onDismissDeleted)
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = { openAdd(scan = true) },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                        ) {
                            Text(stringResource(R.string.scan_shortcut))
                        }
                        Button(
                            onClick = { openAdd(scan = false) },
                            enabled = !busy,
                            modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                        ) {
                            Text(stringResource(R.string.add_item))
                        }
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when {
                state.loading -> item { CircularProgressIndicator(Modifier.padding(20.dp)) }
                state.loadFailed -> item { Text(stringResource(R.string.load_error), color = colors.error) }
                else -> {
                    item(key = "summary") {
                        TripSummary(state, busy, onNextTrip = { confirmingNextTrip = true })
                    }
                    item(key = "list-controls") {
                        Column(
                            Modifier.fillMaxWidth().padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                stringResource(R.string.my_list),
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = { showFavorites = true }, enabled = !busy,
                                    modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.favorites))
                                }
                                FilledTonalButton(onClick = {
                                    filter = GroceryFilter.All
                                    search = ""
                                    onReceipt()
                                }, enabled = !busy, modifier = Modifier.weight(1f)) {
                                    Text(stringResource(R.string.import_receipt))
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = {
                                    filter = GroceryFilter.All
                                    search = ""
                                    onHistory()
                                }, enabled = !busy, modifier = Modifier.weight(1f)) {
                                    Text("Purchase history")
                                }
                                OutlinedButton(onClick = onAccount, enabled = !busy, modifier = Modifier.weight(1f)) {
                                    Text("Account")
                                }
                            }
                            if (state.items.isNotEmpty()) {
                                OutlinedTextField(
                                    value = search,
                                    onValueChange = { search = it },
                                    label = { Text(stringResource(R.string.search_items)) },
                                    trailingIcon = if (search.isNotEmpty()) {
                                        { TextButton(onClick = { search = "" }) { Text(stringResource(R.string.clear_search)) } }
                                    } else null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    GroceryFilter.entries.forEach { option ->
                                        FilterChip(
                                            selected = activeFilter == option,
                                            onClick = { filter = option },
                                            label = { Text(stringResource(option.label)) }
                                        )
                                    }
                                    FilterChip(selected = groupAisles, onClick = { groupAisles = !groupAisles },
                                        label = { Text(stringResource(R.string.aisles)) })
                                    Box {
                                        val sortLabel = stringResource(sort.label)
                                        TextButton(
                                            onClick = { sortMenuOpen = true },
                                            modifier = Modifier.semantics { stateDescription = sortLabel }
                                        ) {
                                            Text(stringResource(R.string.sort_items))
                                        }
                                        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                                            GrocerySort.entries.forEach { option ->
                                                DropdownMenuItem(
                                                    text = { Text(stringResource(option.label)) },
                                                    leadingIcon = { RadioButton(selected = option == sort, onClick = null) },
                                                    onClick = {
                                                        sort = option
                                                        sortMenuOpen = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (visibleItems.isEmpty()) {
                        item(key = "empty") {
                            Surface(shape = RoundedCornerShape(20.dp), color = colors.surfaceVariant) {
                                Column(
                                    Modifier.fillMaxWidth().padding(20.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val title = if (search.isNotBlank()) R.string.no_matches else when (activeFilter) {
                                        GroceryFilter.All -> R.string.empty_title
                                        GroceryFilter.ToBuy -> R.string.all_purchased
                                        GroceryFilter.Purchased -> R.string.none_purchased
                                    }
                                    Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
                                    if (state.items.isEmpty()) {
                                        Text(stringResource(R.string.empty_hint), color = colors.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    val groups = if (groupAisles) {
                        val byAisle = visibleItems.groupBy { Aisle.fromKey(it.aisle) }
                        Aisle.entries.mapNotNull { aisle -> byAisle[aisle]?.let { aisle to it } }
                    } else {
                        listOf(null to visibleItems)
                    }
                    groups.forEach { (aisle, groceries) ->
                        if (aisle != null) item("aisle_${aisle.name}") {
                            Text(stringResource(aisle.label),
                                modifier = Modifier.padding(top = 8.dp, start = 4.dp),
                                color = colors.primary, style = MaterialTheme.typography.titleMedium)
                        }
                        items(groceries, key = { it.id }) { grocery ->
                            GroceryRow(grocery, busy, { onDetails(grocery.id) }, { onPurchased(grocery, it) })
                        }
                    }
                }
            }
        }
    }
    if (showFavorites) {
        FavoritesDialog(state.favorites, busy, onDismiss = { showFavorites = false }, onRemoveFavorite) {
            showFavorites = false
            filter = GroceryFilter.All
            search = ""
            onFavorite(it)
        }
    }
    if (editingBudget) {
        BudgetDialog(state.budgetCents, busy, writeFailed, onDismiss = { editingBudget = false }) { cents ->
            onBudget(cents) { editingBudget = false }
        }
    }
    if (confirmingNextTrip) {
        AlertDialog(
            onDismissRequest = { if (!busy) confirmingNextTrip = false },
            title = { Text(stringResource(R.string.next_trip_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.next_trip_explanation))
                    if (writeFailed) Text(stringResource(R.string.write_error), color = colors.error)
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    onNextTrip {
                        filter = GroceryFilter.All
                        search = ""
                        confirmingNextTrip = false
                    }
                }) { Text(stringResource(R.string.next_trip_confirm)) }
            },
            dismissButton = {
                TextButton(enabled = !busy, onClick = { confirmingNextTrip = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun RecentlyDeletedNotice(name: String, busy: Boolean, onUndo: () -> Unit, onDismiss: () -> Unit) {
    val dismiss = stringResource(R.string.dismiss)
    Snackbar(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
        action = {
            TextButton(
                onClick = onUndo,
                enabled = !busy,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.inversePrimary)
            ) { Text(stringResource(R.string.undo_delete)) }
        },
        dismissAction = {
            IconButton(onClick = onDismiss, enabled = !busy, modifier = Modifier.semantics { contentDescription = dismiss }) {
                Text("×", modifier = Modifier.clearAndSetSemantics {}, color = MaterialTheme.colorScheme.inverseOnSurface)
            }
        }
    ) {
        Text(stringResource(R.string.item_deleted, name), maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TripSummary(state: GroceryUiState, busy: Boolean, onNextTrip: () -> Unit) {
    val forest = Color(0xFF19583B)
    Card(
        colors = CardDefaults.cardColors(containerColor = forest, contentColor = Color.White),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(forest, Color(0xFF276946))))
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(stringResource(R.string.total_cost), style = MaterialTheme.typography.labelLarge)
                    Text(
                        money(state.totalCents),
                        style = MaterialTheme.typography.headlineLarge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.includes_purchased), style = MaterialTheme.typography.bodySmall)
                }
                Image(
                    painter = painterResource(R.drawable.grocery_bag),
                    contentDescription = null,
                    modifier = Modifier.width(80.dp).height(94.dp)
                )
            }
            state.budgetCents?.let { budget ->
                val balance = budget - state.totalCents
                val budgetColor = if (balance >= 0) Color(0xFFE1F3A3) else Color(0xFFFFCFAB)
                Text(
                    stringResource(
                        if (balance >= 0) R.string.budget_remaining else R.string.budget_over,
                        money(kotlin.math.abs(balance)),
                        money(budget)
                    ),
                    color = budgetColor,
                    style = MaterialTheme.typography.labelLarge
                )
                LinearProgressIndicator(
                    progress = { (state.totalCents / budget.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                    color = budgetColor,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }
            if (state.items.isNotEmpty()) {
                FlowRow(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            stringResource(R.string.purchased_count, state.purchasedCount, state.items.size),
                            style = MaterialTheme.typography.labelMedium
                        )
                        if (state.purchasedCount > 0) Text(
                            stringResource(R.string.to_buy_cost, money(state.toBuyCents)),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (state.purchasedCount > 0) {
                        TextButton(
                            onClick = onNextTrip,
                            enabled = !busy,
                            colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE1F3A3))
                        ) { Text(stringResource(R.string.next_trip_action)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun GroceryRow(item: GroceryItem, busy: Boolean, onDetails: () -> Unit, onPurchased: (Boolean) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val purchasedLabel = stringResource(R.string.purchased_item, item.name)
    Card(
        colors = CardDefaults.cardColors(containerColor = if (item.purchased) colors.surfaceVariant else colors.surface),
        border = CardDefaults.outlinedCardBorder(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(start = 4.dp, end = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = item.purchased,
                enabled = !busy,
                onCheckedChange = onPurchased,
                modifier = Modifier.semantics { contentDescription = purchasedLabel }
            )
            Row(
                Modifier.weight(1f).clickable(enabled = !busy, role = Role.Button, onClick = onDetails)
                    .heightIn(min = 64.dp).padding(horizontal = 4.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        item.name,
                        style = MaterialTheme.typography.titleMedium,
                        textDecoration = if (item.purchased) TextDecoration.LineThrough else TextDecoration.None
                    )
                    Text(
                        stringResource(R.string.item_summary, item.quantity, money(item.priceCents)),
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(money(item.totalCents), fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun GroceryHomePreview() {
    GroceryTheme {
        HomeScreen(
            GroceryUiState(items = listOf(GroceryItem(name = "Milk", quantity = 2, priceCents = 325)), loading = false),
            busy = false, onAdd = {}, onDetails = {}, onPurchased = { _, _ -> }, onBudget = { _, _ -> }, onNextTrip = {},
            onRestoreDeleted = {}, onDismissDeleted = {}
        )
    }
}
