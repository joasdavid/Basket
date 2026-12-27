package pt.jvp.basket

data class ShoppingItem(
    val id: String,
    val name: String,
    val quantity: String? = null,
    val isPurchased: Boolean = false,
    val storeId: String? = null,
)
