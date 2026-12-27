package pt.jvp.basket

import androidx.activity.compose.BackHandler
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
    var stores by remember { mutableStateOf(listState.stores) }
    var storeFilter by remember { mutableStateOf<StoreListFilter>(StoreListFilter.All) }
    var showingStores by remember { mutableStateOf(false) }
    var isCreateDialogVisible by remember { mutableStateOf(false) }
    var itemBeingEdited by remember { mutableStateOf<ShoppingItem?>(null) }
    var itemPendingDeletion by remember { mutableStateOf<ShoppingItem?>(null) }
    var isCreateStoreDialogVisible by remember { mutableStateOf(false) }
    var storeBeingEdited by remember { mutableStateOf<Store?>(null) }
    var storePendingDeletion by remember { mutableStateOf<Store?>(null) }

    fun refresh() {
        items = listState.items
        stores = listState.stores
        val currentFilter = storeFilter
        if (currentFilter is StoreListFilter.ByStore && stores.none { it.id == currentFilter.storeId }) {
            storeFilter = StoreListFilter.All
        }
        if (currentFilter is StoreListFilter.WithoutStore && !listState.hasItemsWithoutStore()) {
            storeFilter = StoreListFilter.All
        }
    }

    BackHandler(enabled = showingStores) {
        showingStores = false
    }

    if (showingStores) {
        StoresScreen(
            stores = stores,
            onBack = { showingStores = false },
            onAddStoreClick = { isCreateStoreDialogVisible = true },
            onStoreClick = { storeBeingEdited = it },
            onDeleteRequest = { storePendingDeletion = it },
            modifier = modifier,
        )
    } else {
        ShoppingListScreen(
            items = listState.itemsMatching(storeFilter),
            stores = stores,
            storeFilter = storeFilter,
            hasItemsWithoutStore = listState.hasItemsWithoutStore(),
            isUnfilteredListEmpty = items.isEmpty(),
            onStoreFilterSelected = { storeFilter = it },
            onAddItemClick = { isCreateDialogVisible = true },
            onItemClick = { itemBeingEdited = it },
            onPurchasedChange = { item, purchased ->
                listState.setPurchased(item.id, purchased)
                refresh()
            },
            onDeleteRequest = { itemPendingDeletion = it },
            onManageStoresClick = { showingStores = true },
            modifier = modifier,
        )
    }

    if (isCreateDialogVisible) {
        CreateItemDialog(
            stores = stores,
            onConfirm = { name, quantity, storeId ->
                listState.addItem(name, quantity, storeId)
                refresh()
                isCreateDialogVisible = false
            },
            onDismiss = { isCreateDialogVisible = false },
        )
    }

    itemBeingEdited?.let { item ->
        EditItemDialog(
            item = item,
            stores = stores,
            onConfirm = { name, quantity, storeId ->
                listState.updateItem(item.id, name, quantity, storeId)
                refresh()
                itemBeingEdited = null
            },
            onDismiss = { itemBeingEdited = null },
        )
    }

    itemPendingDeletion?.let { item ->
        DeleteItemDialog(
            onConfirm = {
                listState.removeItem(item.id)
                refresh()
                itemPendingDeletion = null
            },
            onDismiss = { itemPendingDeletion = null },
        )
    }

    if (isCreateStoreDialogVisible) {
        CreateStoreDialog(
            isNameTaken = { name -> listState.storeNameTaken(name) },
            onConfirm = { name ->
                listState.addStore(name)
                refresh()
                isCreateStoreDialogVisible = false
            },
            onDismiss = { isCreateStoreDialogVisible = false },
        )
    }

    storeBeingEdited?.let { store ->
        EditStoreDialog(
            store = store,
            isNameTaken = { name -> listState.storeNameTaken(name, exceptId = store.id) },
            onConfirm = { name ->
                listState.updateStore(store.id, name)
                refresh()
                storeBeingEdited = null
            },
            onDismiss = { storeBeingEdited = null },
        )
    }

    storePendingDeletion?.let { store ->
        DeleteStoreDialog(
            onConfirm = {
                listState.removeStore(store.id)
                refresh()
                storePendingDeletion = null
            },
            onDismiss = { storePendingDeletion = null },
        )
    }
}
