package pt.jvp.basket.presentation.list.ui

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
import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.Store

@Composable
fun EditItemDialog(
    item: ShoppingItem,
    stores: List<Store>,
    onConfirm: (name: String, quantity: String, storeId: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember(item.id) { mutableStateOf(item.name) }
    var quantity by remember(item.id) { mutableStateOf(item.quantity.orEmpty()) }
    var storeId by remember(item.id) { mutableStateOf(item.storeId) }
    val canConfirm = name.trim().isNotEmpty()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.edit_item_title)) },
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
                        .testTag(ShoppingListTestTags.EDIT_NAME),
                    label = { Text(text = stringResource(R.string.item_name_label)) },
                    singleLine = true,
                )
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(ShoppingListTestTags.EDIT_QUANTITY),
                    label = { Text(text = stringResource(R.string.item_quantity_label)) },
                    singleLine = true,
                )
                StorePicker(
                    stores = stores,
                    selectedStoreId = storeId,
                    onStoreSelected = { storeId = it },
                    testTag = ShoppingListTestTags.EDIT_STORE,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name, quantity, storeId) },
                enabled = canConfirm,
                modifier = Modifier.testTag(ShoppingListTestTags.EDIT_CONFIRM),
            ) {
                Text(text = stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(ShoppingListTestTags.EDIT_CANCEL),
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
