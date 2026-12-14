package com.example.grocerygo.ui

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.grocerygo.R
import com.example.grocerygo.scan.PriceTag
import com.example.grocerygo.scan.readReceipt
import com.example.grocerygo.scan.readPriceTag
import java.io.File
import kotlinx.coroutines.CancellationException

@Composable
internal fun PriceTagScanner(
    disabled: Boolean,
    openPickerOnEntry: Boolean,
    onProcessing: (Boolean) -> Unit,
    onReceipt: ((List<ItemInput>) -> Unit)? = null,
    onSuggestion: (PriceTag) -> Unit = {}
) {
    val context = LocalContext.current
    val receiptMode = onReceipt != null
    val receiveReceipt by rememberUpdatedState(onReceipt)
    val scanTitle = if (receiptMode) R.string.scan_receipt else R.string.scan_price_tag
    val suggest by rememberUpdatedState(onSuggestion)
    val processing by rememberUpdatedState(onProcessing)
    var pickerOpen by rememberSaveable { mutableStateOf(openPickerOnEntry) }
    var cameraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var source by rememberSaveable { mutableStateOf<Uri?>(null) }
    var message by rememberSaveable { mutableIntStateOf(0) }

    fun discardCapture() {
        cameraPath?.let { File(it).delete() }
        cameraPath = null
    }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        if (saved) {
            source = cameraPath?.let { FileProvider.getUriForFile(context, "${context.packageName}.scan-files", File(it)) }
            if (source == null) message = R.string.scan_failed
        } else {
            discardCapture()
        }
    }
    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) source = uri
    }

    LaunchedEffect(source) {
        val uri = source ?: return@LaunchedEffect
        processing(true)
        message = 0
        try {
            if (receiptMode) {
                val items = readReceipt(context, uri).map { ItemInput(name = it.name, price = it.price) }
                if (items.isNotEmpty()) receiveReceipt?.invoke(items)
                else message = R.string.receipt_no_items
            } else {
                val result = readPriceTag(context, uri)
                if (result.name != null || result.price != null) suggest(result)
                message = when {
                    result.name == null && result.price == null -> R.string.scan_no_text
                    result.price == null -> R.string.scan_no_price
                    else -> R.string.scan_review
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            message = R.string.scan_failed
        }
        discardCapture()
        source = null
        processing(false)
    }

    OutlinedButton(
        onClick = { pickerOpen = true },
        enabled = !disabled && source == null,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
    ) { Text(stringResource(scanTitle)) }

    if (source != null) {
        LinearProgressIndicator(Modifier.fillMaxWidth())
        Text(stringResource(if (receiptMode) R.string.scanning_receipt else R.string.scanning_price_tag), style = MaterialTheme.typography.bodyMedium)
    }
    if (message != 0) {
        Text(stringResource(message), style = MaterialTheme.typography.bodyMedium)
    }
    if (pickerOpen) {
        AlertDialog(
            onDismissRequest = { pickerOpen = false },
            title = { Text(stringResource(scanTitle)) },
            text = { Text(stringResource(if (receiptMode) R.string.receipt_photo_hint else R.string.scan_instructions)) },
            confirmButton = {
                TextButton(onClick = {
                    pickerOpen = false
                    try {
                        val directory = File(context.cacheDir, "price-tags").apply { mkdirs() }
                        directory.listFiles()?.forEach { it.delete() }
                        val file = File.createTempFile("tag-", ".jpg", directory)
                        cameraPath = file.absolutePath
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.scan-files", file)
                        camera.launch(uri)
                    } catch (_: Exception) {
                        discardCapture()
                        message = R.string.scan_camera_unavailable
                    }
                }) { Text(stringResource(R.string.scan_camera)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    pickerOpen = false
                    try {
                        gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    } catch (_: ActivityNotFoundException) {
                        message = R.string.scan_failed
                    }
                }) { Text(stringResource(R.string.scan_gallery)) }
            }
        )
    }
}
