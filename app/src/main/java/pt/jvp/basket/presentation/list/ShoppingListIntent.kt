package pt.jvp.basket.presentation.list

import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.StoreListFilter

sealed interface ShoppingListIntent {
    data object AddItemClicked : ShoppingListIntent
    data class CreateItemConfirmed(
        val name: String,
        val quantity: String,
        val storeId: String?,
    ) : ShoppingListIntent
    data object CreateItemDismissed : ShoppingListIntent
    data class ItemClicked(val item: ShoppingItem) : ShoppingListIntent
    data class EditItemConfirmed(
        val name: String,
        val quantity: String,
        val storeId: String?,
    ) : ShoppingListIntent
    data object EditItemDismissed : ShoppingListIntent
    data class PurchasedChanged(
        val item: ShoppingItem,
        val isPurchased: Boolean,
    ) : ShoppingListIntent
    data class DeleteRequested(val item: ShoppingItem) : ShoppingListIntent
    data object DeleteConfirmed : ShoppingListIntent
    data object DeleteDismissed : ShoppingListIntent
    data class StoreFilterSelected(val filter: StoreListFilter) : ShoppingListIntent
    data class ItemMoved(val fromIndex: Int, val toIndex: Int) : ShoppingListIntent
    data object ManageStoresClicked : ShoppingListIntent
}
