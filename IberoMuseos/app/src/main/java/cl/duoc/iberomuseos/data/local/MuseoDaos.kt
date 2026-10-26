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

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE itemId = :itemId)")
    suspend fun exists(itemId: String): Boolean

    /** Idempotente: marcar dos veces el mismo ítem conserva una sola fila (KOT-SEC-03). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun delete(itemId: String)
}

/**
 * Primitivas del carrito. Las reglas (deduplicación, topes de cantidad) viven en `RoomCartRepository`;
 * aquí no se usa `REPLACE` porque borra y reinserta la fila, alterando el orden y el `id` de la línea.
 */
@Dao
interface CartLocalDao {
    @Query("SELECT * FROM cart_items ORDER BY added_at_epoch_ms ASC, id ASC")
    fun observeCart(): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): CartItemEntity?

    @Query("SELECT * FROM cart_items WHERE catalogItemId = :catalogItemId AND modality = :modality LIMIT 1")
    suspend fun findByCatalogItem(catalogItemId: String, modality: String): CartItemEntity?

    /** Devuelve -1 si la fila ya existía (índice único compuesto). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(item: CartItemEntity): Long

    @Query("UPDATE cart_items SET quantity = :quantity WHERE id = :id")
    suspend fun updateQuantity(id: String, quantity: Int): Int

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearAll()
}

@Dao
interface OrderLocalDao {
    @Query("SELECT * FROM cached_orders ORDER BY rowid DESC")
    fun observeOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(orders: List<OrderEntity>)
}
