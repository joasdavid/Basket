package pt.jvp.basket.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.repository.ShoppingItemRepository

class InMemoryShoppingItemRepository : ShoppingItemRepository {
    private val mutableItems = MutableStateFlow<List<ShoppingItem>>(emptyList())

    override val items: StateFlow<List<ShoppingItem>> = mutableItems.asStateFlow()

    override fun add(item: ShoppingItem) {
        mutableItems.update { current -> (current + item).sortedBy { it.order } }
    }

    override fun update(item: ShoppingItem): Boolean {
        val current = mutableItems.value
        val index = current.indexOfFirst { it.id == item.id }
        if (index < 0) {
            return false
        }
        mutableItems.value = current.toMutableList()
            .also { it[index] = item }
            .sortedBy { it.order }
        return true
    }

    override fun remove(id: String): Boolean {
        val current = mutableItems.value
        val remaining = current.filterNot { it.id == id }
        if (remaining.size == current.size) {
            return false
        }
        mutableItems.value = remaining
        return true
    }

    override fun clearStoreId(storeId: String) {
        mutableItems.update { current ->
            current.map { item ->
                if (item.storeId == storeId) item.copy(storeId = null) else item
            }
        }
    }

    override fun updateOrders(ordersById: Map<String, Int>): Boolean {
        if (ordersById.isEmpty()) {
            return true
        }
        val current = mutableItems.value
        val currentIds = current.map { it.id }.toSet()
        if (ordersById.keys.any { it !in currentIds }) {
            return false
        }
        mutableItems.value = current
            .map { item ->
                ordersById[item.id]?.let { order -> item.copy(order = order) } ?: item
            }
            .sortedBy { it.order }
        return true
    }

    override fun clear() {
        mutableItems.value = emptyList()
    }
}
