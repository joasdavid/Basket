package pt.jvp.basket.presentation.list

import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.model.StoreListFilter

data class ShoppingListUiState(
    val items: List<ShoppingItem> = emptyList(),
    val stores: List<Store> = emptyList(),
    val storeFilter: StoreListFilter = StoreListFilter.All,
    val hasItemsWithoutStore: Boolean = false,
    val isUnfilteredListEmpty: Boolean = true,
    val isCreateDialogVisible: Boolean = false,
    val itemBeingEdited: ShoppingItem? = null,
    val itemPendingDeletion: ShoppingItem? = null,
)
