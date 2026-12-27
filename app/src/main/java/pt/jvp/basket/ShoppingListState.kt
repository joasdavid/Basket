package pt.jvp.basket

import java.util.UUID

class ShoppingListState {
    private val mutableItems = mutableListOf<ShoppingItem>()

    val items: List<ShoppingItem>
        get() = mutableItems.toList()

    fun addItem(name: String, quantity: String? = null): ShoppingItem? {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) {
            return null
        }
        val trimmedQuantity = quantity?.trim()?.takeIf { it.isNotEmpty() }
        val item = ShoppingItem(
            id = UUID.randomUUID().toString(),
            name = trimmedName,
            quantity = trimmedQuantity,
        )
        mutableItems.add(item)
        return item
    }

    fun updateItem(id: String, name: String, quantity: String? = null): ShoppingItem? {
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
}
