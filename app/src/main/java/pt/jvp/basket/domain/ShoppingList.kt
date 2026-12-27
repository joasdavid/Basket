package pt.jvp.basket.domain

import java.util.UUID
import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.Store
import pt.jvp.basket.domain.model.StoreListFilter
import pt.jvp.basket.domain.repository.ShoppingItemRepository
import pt.jvp.basket.domain.repository.StoreRepository

class ShoppingList(
    private val itemRepository: ShoppingItemRepository,
    private val storeRepository: StoreRepository,
    private val idGenerator: () -> String = { UUID.randomUUID().toString() },
) {
    val items: List<ShoppingItem>
        get() = itemRepository.items.value

    val stores: List<Store>
        get() = storeRepository.stores.value

    fun itemsMatching(filter: StoreListFilter): List<ShoppingItem> {
        return when (filter) {
            StoreListFilter.All -> items
            StoreListFilter.WithoutStore -> items.filter { it.storeId == null }
            is StoreListFilter.ByStore -> items.filter { it.storeId == filter.storeId }
        }
    }

    fun hasItemsWithoutStore(): Boolean {
        return items.any { it.storeId == null }
    }

    fun addItem(name: String, quantity: String? = null, storeId: String? = null): ShoppingItem? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return null
        }
        val trimmedQuantity = quantity?.trim()?.takeIf { it.isNotEmpty() }
        val item = ShoppingItem(
            id = idGenerator(),
            name = trimmedName,
            quantity = trimmedQuantity,
            storeId = resolvedStoreId(storeId),
            order = nextItemOrder(),
        )
        itemRepository.add(item)
        return item
    }

    fun updateItem(
        id: String,
        name: String,
        quantity: String? = null,
        storeId: String? = null,
    ): ShoppingItem? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return null
        }
        val current = items.firstOrNull { it.id == id } ?: return null
        val trimmedQuantity = quantity?.trim()?.takeIf { it.isNotEmpty() }
        val updated = current.copy(
            name = trimmedName,
            quantity = trimmedQuantity,
            storeId = resolvedStoreId(storeId),
        )
        return if (itemRepository.update(updated)) updated else null
    }

    fun removeItem(id: String): Boolean {
        return itemRepository.remove(id)
    }

    fun setPurchased(id: String, isPurchased: Boolean): ShoppingItem? {
        val current = items.firstOrNull { it.id == id } ?: return null
        val updated = current.copy(isPurchased = isPurchased)
        return if (itemRepository.update(updated)) updated else null
    }

    fun togglePurchased(id: String): ShoppingItem? {
        val current = items.firstOrNull { it.id == id } ?: return null
        return setPurchased(id, !current.isPurchased)
    }

    fun moveItem(
        fromIndex: Int,
        toIndex: Int,
        filter: StoreListFilter = StoreListFilter.All,
    ): Boolean {
        if (fromIndex == toIndex) {
            return true
        }
        val visible = itemsMatching(filter)
        if (fromIndex !in visible.indices || toIndex !in visible.indices) {
            return false
        }
        val orderedVisibleIds = visible.map { it.id }.toMutableList()
        val movedId = orderedVisibleIds.removeAt(fromIndex)
        orderedVisibleIds.add(toIndex, movedId)
        return reorderVisibleItems(orderedVisibleIds)
    }

    private fun reorderVisibleItems(orderedVisibleIds: List<String>): Boolean {
        val visible = items.filter { it.id in orderedVisibleIds.toSet() }
        if (orderedVisibleIds.size != visible.size) {
            return false
        }
        val itemsById = visible.associateBy { it.id }
        if (orderedVisibleIds.any { it !in itemsById }) {
            return false
        }
        val slotOrders = visible.map { it.order }
        val updatedOrders = orderedVisibleIds.mapIndexedNotNull { index, id ->
            val item = itemsById.getValue(id)
            val newOrder = slotOrders[index]
            if (item.order == newOrder) null else id to newOrder
        }.toMap()
        return itemRepository.updateOrders(updatedOrders)
    }

    private fun nextItemOrder(): Int {
        return (items.maxOfOrNull { it.order } ?: -1) + 1
    }

    fun addStore(name: String): Store? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || storeNameTaken(trimmedName)) {
            return null
        }
        val store = Store(
            id = idGenerator(),
            name = trimmedName,
        )
        storeRepository.add(store)
        return store
    }

    fun updateStore(id: String, name: String): Store? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || storeNameTaken(trimmedName, exceptId = id)) {
            return null
        }
        val current = stores.firstOrNull { it.id == id } ?: return null
        val updated = current.copy(name = trimmedName)
        return if (storeRepository.update(updated)) updated else null
    }

    fun removeStore(id: String): Boolean {
        val removed = storeRepository.remove(id)
        if (removed) {
            itemRepository.clearStoreId(id)
        }
        return removed
    }

    fun storeNameTaken(name: String, exceptId: String? = null): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return false
        }
        return stores.any { store ->
            store.id != exceptId && store.name.equals(trimmedName, ignoreCase = true)
        }
    }

    fun resolvedFilter(filter: StoreListFilter): StoreListFilter {
        return when (filter) {
            StoreListFilter.All -> filter
            StoreListFilter.WithoutStore -> {
                if (hasItemsWithoutStore()) filter else StoreListFilter.All
            }
            is StoreListFilter.ByStore -> {
                if (stores.any { it.id == filter.storeId }) filter else StoreListFilter.All
            }
        }
    }

    private fun resolvedStoreId(storeId: String?): String? {
        if (storeId == null) {
            return null
        }
        return storeId.takeIf { id -> stores.any { it.id == id } }
    }
}
