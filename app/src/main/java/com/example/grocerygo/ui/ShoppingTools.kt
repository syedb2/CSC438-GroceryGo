package com.example.grocerygo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.Aisle
import com.example.grocerygo.data.FavoriteGrocery

internal val Aisle.label: Int
    get() = when (this) {
        Aisle.PRODUCE -> R.string.aisle_produce
        Aisle.DAIRY -> R.string.aisle_dairy
        Aisle.BAKERY -> R.string.aisle_bakery
        Aisle.PANTRY -> R.string.aisle_pantry
        Aisle.FROZEN -> R.string.aisle_frozen
        Aisle.OTHER -> R.string.aisle_other
    }

@Composable
internal fun AislePicker(aisle: Aisle, enabled: Boolean, suggested: Boolean = false, onSelect: (Aisle) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val label = stringResource(aisle.label)
    Box {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled) {
            Text(stringResource(if (suggested) R.string.suggested_aisle else R.string.item_aisle, label))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Aisle.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label)) },
                    leadingIcon = { RadioButton(selected = option == aisle, onClick = null) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
internal fun FavoritesDialog(
    favorites: List<FavoriteGrocery>, busy: Boolean, onDismiss: () -> Unit,
    onRemove: (String) -> Unit, onSelect: (FavoriteGrocery) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.favorites)) },
        text = {
            if (favorites.isEmpty()) Text(stringResource(R.string.favorites_empty))
            else Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(stringResource(R.string.favorites_hint))
                LazyColumn(Modifier.heightIn(max = 280.dp)) {
                    items(favorites, key = { it.normalizedName }) { favorite ->
                        ListItem(
                            headlineContent = { Text(favorite.name) },
                            supportingContent = {
                                Text(stringResource(R.string.favorite_price_details,
                                    stringResource(Aisle.fromKey(favorite.aisle).label), money(favorite.priceCents)))
                            },
                            trailingContent = {
                                val label = stringResource(R.string.remove_named_favorite, favorite.name)
                                IconButton(onClick = { onRemove(favorite.normalizedName) }, enabled = !busy,
                                    modifier = Modifier.semantics { contentDescription = label }) {
                                    Text("★", modifier = Modifier.clearAndSetSemantics {},
                                        color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                                }
                            },
                            modifier = Modifier.clickable(enabled = !busy) { onSelect(favorite) }
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.dismiss)) } }
    )
}
