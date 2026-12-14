package com.example.grocerygo.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.grocerygo.R
import com.example.grocerygo.data.Aisle

@Composable
fun ItemForm(
    initial: ItemInput = ItemInput(),
    busy: Boolean,
    saveLabel: String,
    allowScan: Boolean = false,
    openScanner: Boolean = false,
    onSave: (ItemInput) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initial.name) }
    var quantity by rememberSaveable { mutableStateOf(initial.quantity) }
    var price by rememberSaveable { mutableStateOf(initial.price) }
    var aisle by rememberSaveable { mutableStateOf(initial.aisle) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    var scanning by remember { mutableStateOf(false) }
    val fieldsEnabled = !busy && !scanning
    val input = ItemInput(name, quantity, price, aisle)
    val focusManager = LocalFocusManager.current
    val submit = {
        attempted = true
        if (fieldsEnabled && input.isValid) {
            focusManager.clearFocus()
            onSave(input)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        if (allowScan) {
            PriceTagScanner(disabled = busy, openPickerOnEntry = openScanner, onProcessing = { scanning = it }) { suggestion ->
                suggestion.name?.let {
                    if (name != it) aisle = null
                    name = it
                }
                suggestion.price?.let { price = it }
                attempted = false
            }
        }
        OutlinedTextField(value = name, onValueChange = { name = it },
            label = { Text(stringResource(R.string.item_name)) }, singleLine = true, enabled = fieldsEnabled,
            isError = attempted && !input.nameValid,
            supportingText = if (attempted && !input.nameValid) {
                { Text(stringResource(R.string.name_error)) }
            } else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("name"))
        OutlinedTextField(value = quantity, onValueChange = { quantity = it },
            label = { Text(stringResource(R.string.quantity)) }, singleLine = true, enabled = fieldsEnabled,
            isError = attempted && !input.quantityValid,
            supportingText = if (attempted && !input.quantityValid) {
                { Text(stringResource(R.string.quantity_error)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().testTag("quantity"))
        OutlinedTextField(value = price, onValueChange = { price = it },
            label = { Text(stringResource(R.string.unit_price)) }, singleLine = true, enabled = fieldsEnabled,
            isError = attempted && !input.priceValid,
            supportingText = if (attempted && !input.priceValid) {
                { Text(stringResource(R.string.price_error)) }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth().testTag("price"))
        AislePicker(input.suggestedAisle, fieldsEnabled, suggested = aisle == null && name.isNotBlank()) { aisle = it }
        if (input.isValid) {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer) {
                Text(stringResource(R.string.item_total, money(input.toItem().totalCents)),
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    style = MaterialTheme.typography.titleMedium)
            }
        }
        Button(onClick = submit, enabled = fieldsEnabled,
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("save")) {
            Text(if (busy) stringResource(R.string.saving) else saveLabel)
        }
    }
}
