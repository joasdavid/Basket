package pt.jvp.basket.presentation.list.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

import pt.jvp.basket.R
import pt.jvp.basket.ShoppingListTestTags
import pt.jvp.basket.domain.model.Store

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorePicker(
    stores: List<Store>,
    selectedStoreId: String?,
    onStoreSelected: (String?) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = stores.firstOrNull { it.id == selectedStoreId }?.name
        ?: stringResource(R.string.no_store)

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag),
            readOnly = true,
            label = { Text(text = stringResource(R.string.item_store_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text(text = stringResource(R.string.no_store)) },
                onClick = {
                    onStoreSelected(null)
                    expanded = false
                },
                modifier = Modifier.testTag(ShoppingListTestTags.STORE_OPTION_NONE),
            )
            stores.forEach { store ->
                DropdownMenuItem(
                    text = { Text(text = store.name) },
                    onClick = {
                        onStoreSelected(store.id)
                        expanded = false
                    },
                    modifier = Modifier.testTag(ShoppingListTestTags.storeOption(store.id)),
                )
            }
        }
    }
}
