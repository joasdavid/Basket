package pt.jvp.basket.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface StoreDao {
    @Query("SELECT * FROM stores ORDER BY position ASC")
    suspend fun getAll(): List<StoreEntity>

    @Query("SELECT COALESCE(MAX(position), -1) FROM stores")
    suspend fun maxPosition(): Int

    @Insert
    suspend fun insert(store: StoreEntity)

    @Update
    suspend fun update(store: StoreEntity): Int

    @Query("DELETE FROM stores WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("DELETE FROM stores")
    suspend fun clear()
}
