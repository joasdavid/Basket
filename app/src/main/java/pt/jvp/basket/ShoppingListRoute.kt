package pt.jvp.basket

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun ShoppingListRoute(
    modifier: Modifier = Modifier,
) {
    val listState = remember { ShoppingListState() }
    var items by remember { mutableStateOf(listState.items) }
    var isCreateDialogVisible by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<ShoppingItem?>(null) }
    var itemPendingDeletion by remember { mutableStateOf<ShoppingItem?>(null) }

    fun refreshItems() {
        items = listState.items
    }

    ShoppingListScreen(
        items = items,
        onAddItemClick = { isCreateDialogVisible = true },
        onItemClick = { itemBeingEdited = it },
        onPurchasedChange = { item, purchased ->
            listState.setPurchased(item.id, purchased)
            refreshItems()
        },
        onDeleteRequest = { itemPendingDeletion = it },
        modifier = modifier,
    )

    if (isCreateDialogVisible) {
        CreateItemDialog(
            onConfirm = { name, quantity ->
                listState.addItem(name, quantity)
                refreshItems()
                isCreateDialogVisible = false
            },
            onDismiss = { isCreateDialogVisible = false },
        )
    }

    itemBeingEdited?.let { item ->
        EditItemDialog(
            item = item,
            onConfirm = { name, quantity ->
                listState.updateItem(item.id, name, quantity)
                refreshItems()
                itemBeingEdited = null
            },
            onDismiss = { itemBeingEdited = null },
        )
    }

    itemPendingDeletion?.let { item ->
        DeleteItemDialog(
            onConfirm = {
                listState.removeItem(item.id)
                refreshItems()
                itemPendingDeletion = null
            },
            onDismiss = { itemPendingDeletion = null },
        )
    }
}
