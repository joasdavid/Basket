package pt.jvp.basket.data.local

import pt.jvp.basket.domain.model.ShoppingItem
import pt.jvp.basket.domain.model.Store

fun ShoppingItemEntity.toDomain(): ShoppingItem {
    return ShoppingItem(
        id = id,
        name = name,
        quantity = quantity,
        isPurchased = isPurchased,
        storeId = storeId,
        order = order,
    )
}

fun ShoppingItem.toEntity(): ShoppingItemEntity {
    return ShoppingItemEntity(
        id = id,
        name = name,
        quantity = quantity,
        isPurchased = isPurchased,
        storeId = storeId,
        order = order,
    )
}

fun StoreEntity.toDomain(): Store {
    return Store(
        id = id,
        name = name,
    )
}

fun Store.toEntity(position: Int): StoreEntity {
    return StoreEntity(
        id = id,
        name = name,
        position = position,
    )
}
