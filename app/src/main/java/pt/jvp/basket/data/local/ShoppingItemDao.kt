package pt.jvp.basket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface ShoppingItemDao {
    @Query("SELECT * FROM shopping_items ORDER BY item_order ASC")
    suspend fun getAll(): List<ShoppingItemEntity>

    @Insert
    suspend fun insert(item: ShoppingItemEntity)

    @Update
    suspend fun update(item: ShoppingItemEntity): Int

    @Query("DELETE FROM shopping_items WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("UPDATE shopping_items SET storeId = NULL WHERE storeId = :storeId")
    suspend fun clearStoreId(storeId: String)

    @Query("UPDATE shopping_items SET item_order = :order WHERE id = :id")
    suspend fun updateOrder(id: String, order: Int)

    @Query("DELETE FROM shopping_items")
    suspend fun clear()

    @Transaction
    suspend fun updateOrders(ordersById: Map<String, Int>) {
        ordersById.forEach { (id, order) ->
            updateOrder(id, order)
        }
    }
}
