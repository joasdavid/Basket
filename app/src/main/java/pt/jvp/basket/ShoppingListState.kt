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
}
