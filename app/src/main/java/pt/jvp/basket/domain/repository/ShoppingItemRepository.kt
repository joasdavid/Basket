package pt.jvp.basket.domain.repository

import kotlinx.coroutines.flow.StateFlow
import pt.jvp.basket.domain.model.ShoppingItem

interface ShoppingItemRepository {
    val items: StateFlow<List<ShoppingItem>>

    fun add(item: ShoppingItem)

    fun update(item: ShoppingItem): Boolean

    fun remove(id: String): Boolean

    fun clearStoreId(storeId: String)

    fun updateOrders(ordersById: Map<String, Int>): Boolean

    fun clear()
}
