package pt.jvp.basket

import java.util.UUID

class ShoppingListState {
    private val mutableItems = mutableListOf<ShoppingItem>()
    private val mutableStores = mutableListOf<Store>()

    val items: List<ShoppingItem>
        get() = mutableItems.toList()

    val stores: List<Store>
        get() = mutableStores.toList()

    fun itemsMatching(filter: StoreListFilter): List<ShoppingItem> {
        return when (filter) {
            StoreListFilter.All -> items
            StoreListFilter.WithoutStore -> mutableItems.filter { it.storeId == null }
            is StoreListFilter.ByStore -> mutableItems.filter { it.storeId == filter.storeId }
        }
    }

    fun hasItemsWithoutStore(): Boolean {
        return mutableItems.any { it.storeId == null }
    }

    fun addItem(name: String, quantity: String? = null, storeId: String? = null): ShoppingItem? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return null
        }
        val trimmedQuantity = quantity?.trim()?.takeIf { it.isNotEmpty() }
        val item = ShoppingItem(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            quantity = trimmedQuantity,
            storeId = resolvedStoreId(storeId),
        )
        mutableItems.add(item)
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
        val index = mutableItems.indexOfFirst { it.id == id }
        if (index < 0) {
            return null
        }
        val trimmedQuantity = quantity?.trim()?.takeIf { it.isNotEmpty() }
        val updated = mutableItems[index].copy(
            name = trimmedName,
            quantity = trimmedQuantity,
            storeId = resolvedStoreId(storeId),
        )
        mutableItems[index] = updated
        return updated
    }

    fun removeItem(id: String): Boolean {
        return mutableItems.removeAll { it.id == id }
    }

    fun setPurchased(id: String, isPurchased: Boolean): ShoppingItem? {
        val index = mutableItems.indexOfFirst { it.id == id }
        if (index < 0) {
            return null
        }
        val updated = mutableItems[index].copy(isPurchased = isPurchased)
        mutableItems[index] = updated
        return updated
    }

    fun togglePurchased(id: String): ShoppingItem? {
        val current = mutableItems.firstOrNull { it.id == id } ?: return null
        return setPurchased(id, !current.isPurchased)
    }

    fun addStore(name: String): Store? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || storeNameTaken(trimmedName)) {
            return null
        }
        val store = Store(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
        )
        mutableStores.add(store)
        return store
    }

    fun updateStore(id: String, name: String): Store? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty() || storeNameTaken(trimmedName, exceptId = id)) {
            return null
        }
        val index = mutableStores.indexOfFirst { it.id == id }
        if (index < 0) {
            return null
        }
        val updated = mutableStores[index].copy(name = trimmedName)
        mutableStores[index] = updated
        return updated
    }

    fun removeStore(id: String): Boolean {
        val removed = mutableStores.removeAll { it.id == id }
        if (removed) {
            mutableItems.replaceAll { item ->
                if (item.storeId == id) item.copy(storeId = null) else item
            }
        }
        return removed
    }

    fun storeNameTaken(name: String, exceptId: String? = null): Boolean {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return false
        }
        return mutableStores.any { store ->
            store.id != exceptId && store.name.equals(trimmedName, ignoreCase = true)
        }
    }

    private fun resolvedStoreId(storeId: String?): String? {
        if (storeId == null) {
            return null
        }
        return storeId.takeIf { id -> mutableStores.any { it.id == id } }
    }
}
