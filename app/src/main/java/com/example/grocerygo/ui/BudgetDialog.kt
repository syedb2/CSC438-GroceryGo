package com.example.grocerygo.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.example.grocerygo.R

@Composable
fun BudgetDialog(
    budgetCents: Long?,
    busy: Boolean,
    writeFailed: Boolean,
    onDismiss: () -> Unit,
    onSave: (Long?) -> Unit
) {
    var value by rememberSaveable { mutableStateOf(budgetCents?.let(::dollarInputValue).orEmpty()) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val cents = priceToCents(value.trim())?.takeIf { it > 0 }
    val invalid = attempted && cents == null

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(stringResource(R.string.trip_budget)) },
        text = {
            Column {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text(stringResource(R.string.budget_amount)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    enabled = !busy,
                    isError = invalid,
                    supportingText = if (invalid) { { Text(stringResource(R.string.budget_error)) } } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                if (writeFailed) {
                    Text(stringResource(R.string.write_error), color = MaterialTheme.colorScheme.error)
                }
                if (budgetCents != null) {
                    TextButton(onClick = { onSave(null) }, enabled = !busy) {
                        Text(stringResource(R.string.remove_budget), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy,
                onClick = {
                    attempted = true
                    cents?.let { onSave(it) }
                }
            ) {
                Text(stringResource(R.string.save_budget))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !busy) { Text(stringResource(R.string.cancel)) }
        }
    )
}
