package pt.jvp.basket.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val quantity: String?,
    val isPurchased: Boolean,
    val storeId: String?,
    @ColumnInfo(name = "item_order") val order: Int,
)
