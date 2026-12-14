package com.example.grocerygo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.Aisle

private data class DraftLine(val input: ItemInput, val selected: Boolean = true)

private val draftsSaver = listSaver<List<DraftLine>, String>(
    save = { lines -> lines.flatMap {
        listOf(it.input.name, it.input.quantity, it.input.price, it.input.aisle?.name.orEmpty(), it.selected.toString())
    } },
    restore = { saved ->
        saved.chunked(5).map { (name, quantity, price, aisle, selected) ->
            DraftLine(ItemInput(name, quantity, price, aisle.takeIf(String::isNotEmpty)?.let(Aisle::fromKey)), selected.toBoolean())
        }
    }
)

@Composable
fun ReceiptScreen(busy: Boolean, onBack: () -> Unit, onImport: (List<ItemInput>) -> Unit) {
    var drafts by rememberSaveable(stateSaver = draftsSaver) { mutableStateOf(emptyList()) }
    var expanded by rememberSaveable { mutableIntStateOf(-1) }
    var scanning by remember { mutableStateOf(false) }
    val enabled = !busy && !scanning
    val selected = drafts.filter { it.selected }.map { it.input }
    val selectedTotal = selected.filter { it.isValid }.sumOf { it.toItem().totalCents }

    ItemPage(stringResource(R.string.import_receipt), !enabled, onBack) {
        Text(stringResource(if (drafts.isEmpty()) R.string.receipt_photo_hint else R.string.receipt_review),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        PriceTagScanner(disabled = busy, openPickerOnEntry = false, onProcessing = { scanning = it }, onReceipt = { items ->
            expanded = -1
            drafts = items.map { DraftLine(it) }
        })
        if (drafts.isNotEmpty()) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium) {
                Text(pluralStringResource(R.plurals.receipt_review_subtitle, selected.size, selected.size, money(selectedTotal)),
                    Modifier.fillMaxWidth().padding(16.dp), style = MaterialTheme.typography.titleMedium)
            }
            drafts.forEachIndexed { index, draft ->
                ReceiptDraftCard(
                    draft = draft, index = index, enabled = enabled, expanded = expanded == index,
                    onExpand = { expanded = if (expanded == index) -1 else index },
                    onChange = { updated ->
                        drafts = drafts.toMutableList().apply { this[index] = updated }
                    }
                )
            }
            Button(onClick = { onImport(selected) },
                enabled = enabled && selected.isNotEmpty() && selected.all { it.isValid },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(if (busy) stringResource(R.string.saving) else stringResource(R.string.receipt_add_items))
            }
        }
    }
}

@Composable
private fun ReceiptDraftCard(
    draft: DraftLine, index: Int, enabled: Boolean, expanded: Boolean,
    onExpand: () -> Unit, onChange: (DraftLine) -> Unit
) {
    val input = draft.input
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                val label = stringResource(R.string.receipt_item_label, index + 1)
                Checkbox(checked = draft.selected, onCheckedChange = { onChange(draft.copy(selected = it)) },
                    enabled = enabled, modifier = Modifier.semantics { contentDescription = label })
                Column(Modifier.weight(1f)) {
                    Text(input.name.ifBlank { label }, style = MaterialTheme.typography.titleMedium)
                    Text(if (input.isValid) money(input.toItem().totalCents) else stringResource(R.string.receipt_invalid),
                        color = if (input.isValid) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error)
                }
                TextButton(onClick = onExpand, enabled = enabled) {
                    Text(stringResource(if (expanded) R.string.receipt_done_editing else R.string.edit_item))
                }
            }
            if (expanded) {
                OutlinedTextField(input.name, { onChange(draft.copy(input = input.copy(name = it))) },
                    label = { Text(stringResource(R.string.item_name)) }, isError = !input.nameValid,
                    singleLine = true, enabled = enabled, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(input.quantity, { onChange(draft.copy(input = input.copy(quantity = it))) },
                    label = { Text(stringResource(R.string.quantity)) }, isError = !input.quantityValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, enabled = enabled,
                    modifier = Modifier.fillMaxWidth())
                OutlinedTextField(input.price, { onChange(draft.copy(input = input.copy(price = it))) },
                    label = { Text(stringResource(R.string.unit_price)) }, isError = !input.priceValid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, enabled = enabled,
                    modifier = Modifier.fillMaxWidth())
                AislePicker(input.suggestedAisle, enabled) { onChange(draft.copy(input = input.copy(aisle = it))) }
            }
        }
    }
}
