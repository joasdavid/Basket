package pt.jvp.basket.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ShoppingItemEntity::class, StoreEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class BasketDatabase : RoomDatabase() {
    abstract fun shoppingItemDao(): ShoppingItemDao

    abstract fun storeDao(): StoreDao

    companion object {
        const val NAME = "basket.db"
    }
}
