package pt.jvp.basket.presentation.stores.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp

import pt.jvp.basket.R
import pt.jvp.basket.ShoppingListTestTags
import pt.jvp.basket.domain.model.Store

@Composable
fun EditStoreDialog(
    store: Store,
    isNameTaken: (String) -> Boolean,
    onConfirm: (name: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(store.id) { mutableStateOf(store.name) }
    val trimmedName = name.trim()
    val duplicate = trimmedName.isNotEmpty() && isNameTaken(trimmedName)
    val canConfirm = trimmedName.isNotEmpty() && !duplicate

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.edit_store_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(ShoppingListTestTags.EDIT_STORE_NAME),
                    label = { Text(text = stringResource(R.string.store_name_label)) },
                    singleLine = true,
                    isError = duplicate,
                )
                if (duplicate) {
                    Text(
                        text = stringResource(R.string.store_name_taken),
                        modifier = Modifier.testTag(ShoppingListTestTags.EDIT_STORE_ERROR),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name) },
                enabled = canConfirm,
                modifier = Modifier.testTag(ShoppingListTestTags.EDIT_STORE_CONFIRM),
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(ShoppingListTestTags.EDIT_STORE_CANCEL),
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
