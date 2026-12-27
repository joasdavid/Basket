package pt.jvp.basket.presentation.stores.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource

import pt.jvp.basket.R
import pt.jvp.basket.ShoppingListTestTags

@Composable
fun DeleteStoreDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.delete_store_title)) },
        text = { Text(text = stringResource(R.string.delete_store_message)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                modifier = Modifier.testTag(ShoppingListTestTags.DELETE_STORE_CONFIRM),
            ) {
                Text(text = stringResource(R.string.action_delete))
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(ShoppingListTestTags.DELETE_STORE_CANCEL),
            ) {
                Text(text = stringResource(R.string.action_cancel))
            }
        },
    )
}
