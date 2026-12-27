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

    ShoppingListScreen(
        items = items,
        onAddItemClick = { isCreateDialogVisible = true },
        modifier = modifier,
    )

    if (isCreateDialogVisible) {
        CreateItemDialog(
            onConfirm = { name, quantity ->
                listState.addItem(name, quantity)
                items = listState.items
                isCreateDialogVisible = false
            },
            onDismiss = { isCreateDialogVisible = false },
        )
    }
}
