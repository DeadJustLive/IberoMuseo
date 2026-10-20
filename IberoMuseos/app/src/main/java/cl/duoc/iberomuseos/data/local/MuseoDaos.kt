// @pca:start
// @id(data.local.daos)
// @kind(service)
// @limit(lines: 140)
// @contract(daos: CatalogLocalDao, FavoriteLocalDao, CartLocalDao, OrderLocalDao)
// @relates(data.local.entities)
// @desc(DAOs Room reactivos con Flow y OnConflictStrategy.REPLACE para persistencia local Offline-First)
// @pca:end
package cl.duoc.iberomuseos.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogLocalDao {
    @Query("SELECT * FROM catalog_items ORDER BY title ASC")
    fun observeAll(): Flow<List<CatalogItemEntity>>

    @Query("SELECT COUNT(*) FROM catalog_items")
    suspend fun count(): Int

    @Query("SELECT * FROM sync_metadata WHERE `key` = :key LIMIT 1")
    suspend fun getSyncMetadata(key: String): SyncMetadataEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMetadata(meta: SyncMetadataEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CatalogItemEntity>)
}

@Dao
interface FavoriteLocalDao {
    @Query("SELECT itemId FROM favorites ORDER BY addedAtEpochMs DESC")
    fun observeFavoriteIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun delete(itemId: String)
}

@Dao
interface CartLocalDao {
    @Query("SELECT * FROM cart_items")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT COUNT(*) FROM cart_items")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: CartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<CartItemEntity>)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

@Dao
interface OrderLocalDao {
    @Query("SELECT * FROM cached_orders")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(orders: List<OrderEntity>)
}
