package pt.jvp.basket.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

import pt.jvp.basket.domain.ShoppingList
import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.StoreListFilter
import pt.jvp.basket.domain.repository.ShoppingItemRepository
import pt.jvp.basket.domain.repository.StoreRepository

class ShoppingListViewModel(
    private val shoppingList: ShoppingList,
    private val itemRepository: ShoppingItemRepository,
    private val storeRepository: StoreRepository,
) : ViewModel() {
    private val storeFilter = MutableStateFlow<StoreListFilter>(StoreListFilter.All)
    private val dialogState = MutableStateFlow(DialogState())

    val uiState: StateFlow<ShoppingListUiState> = combine(
        itemRepository.items,
        storeRepository.stores,
        storeFilter,
        dialogState,
    ) { items, stores, filter, dialogs ->
        val resolvedFilter = shoppingList.resolvedFilter(filter)
        ShoppingListUiState(
            items = itemsMatching(items, resolvedFilter),
            stores = stores,
            storeFilter = resolvedFilter,
            hasItemsWithoutStore = items.any { it.storeId == null },
            isUnfilteredListEmpty = items.isEmpty(),
            isCreateDialogVisible = dialogs.isCreateDialogVisible,
            itemBeingEdited = dialogs.itemBeingEdited,
            itemPendingDeletion = dialogs.itemPendingDeletion,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = ShoppingListUiState(),
    )

    init {
        viewModelScope.launch {
            combine(
                itemRepository.items,
                storeRepository.stores,
                storeFilter,
            ) { _, _, filter ->
                shoppingList.resolvedFilter(filter)
            }.collect { resolved ->
                if (resolved != storeFilter.value) {
                    storeFilter.value = resolved
                }
            }
        }
    }

    fun onIntent(intent: ShoppingListIntent) {
        when (intent) {
            ShoppingListIntent.AddItemClicked -> {
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = true)
            }
            is ShoppingListIntent.CreateItemConfirmed -> {
                shoppingList.addItem(intent.name, intent.quantity, intent.storeId)
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = false)
            }
            ShoppingListIntent.CreateItemDismissed -> {
                dialogState.value = dialogState.value.copy(isCreateDialogVisible = false)
            }
            is ShoppingListIntent.ItemClicked -> {
                dialogState.value = dialogState.value.copy(itemBeingEdited = intent.item)
            }
            is ShoppingListIntent.EditItemConfirmed -> {
                val item = dialogState.value.itemBeingEdited ?: return
                shoppingList.updateItem(item.id, intent.name, intent.quantity, intent.storeId)
                dialogState.value = dialogState.value.copy(itemBeingEdited = null)
            }
            ShoppingListIntent.EditItemDismissed -> {
                dialogState.value = dialogState.value.copy(itemBeingEdited = null)
            }
            is ShoppingListIntent.PurchasedChanged -> {
                shoppingList.setPurchased(intent.item.id, intent.isPurchased)
            }
            is ShoppingListIntent.DeleteRequested -> {
                dialogState.value = dialogState.value.copy(itemPendingDeletion = intent.item)
            }
            ShoppingListIntent.DeleteConfirmed -> {
                val item = dialogState.value.itemPendingDeletion ?: return
                shoppingList.removeItem(item.id)
                dialogState.value = dialogState.value.copy(itemPendingDeletion = null)
            }
            ShoppingListIntent.DeleteDismissed -> {
                dialogState.value = dialogState.value.copy(itemPendingDeletion = null)
            }
            is ShoppingListIntent.StoreFilterSelected -> {
                storeFilter.value = intent.filter
            }
            is ShoppingListIntent.ItemMoved -> {
                shoppingList.moveItem(
                    fromIndex = intent.fromIndex,
                    toIndex = intent.toIndex,
                    filter = shoppingList.resolvedFilter(storeFilter.value),
                )
            }
            ShoppingListIntent.ManageStoresClicked -> Unit
        }
        syncFilter()
    }

    private fun syncFilter() {
        val resolved = shoppingList.resolvedFilter(storeFilter.value)
        if (resolved != storeFilter.value) {
            storeFilter.value = resolved
        }
    }

    private fun itemsMatching(
        items: List<ShoppingItem>,
        filter: StoreListFilter,
    ): List<ShoppingItem> {
        return when (filter) {
            StoreListFilter.All -> items
            StoreListFilter.WithoutStore -> items.filter { it.storeId == null }
            is StoreListFilter.ByStore -> items.filter { it.storeId == filter.storeId }
        }
    }

    private data class DialogState(
        val isCreateDialogVisible: Boolean = false,
        val itemBeingEdited: ShoppingItem? = null,
        val itemPendingDeletion: ShoppingItem? = null,
    )
}
