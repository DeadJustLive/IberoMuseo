// @pca:start
// @id(data.local.entities)
// @kind(model)
// @limit(lines: 120)
// @contract(entities: CatalogItemEntity, SyncMetadataEntity, FavoriteEntity, CartItemEntity, OrderEntity)
// @desc(Entidades Room SQLite para cache local Offline-First de catalogo, sincronizacion, favoritos, carrito y pedidos)
// @pca:end
package cl.duoc.iberomuseos.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidad Room para persistir el catálogo local y operar sin conexión (Req #4 / US-08).
 */
@Entity(tableName = "catalog_items")
data class CatalogItemEntity(
    @PrimaryKey val id: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val description: String,
    val priceClp: Int,
    val weightKg: Double,
    val isVirtual: Boolean,
    val modalityBadge: String,
    val imageUrl: String,
    val ean13: String?,
)

/**
 * Metadatos de versión de sincronización para decidir si actualizar desde red o usar datos existentes.
 */
@Entity(tableName = "sync_metadata")
data class SyncMetadataEntity(
    @PrimaryKey val key: String,
    val versionHash: String,
    val updatedAtEpochMs: Long,
)

/**
 * Ítem marcado como favorito en almacenamiento local Room.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val itemId: String,
    val addedAtEpochMs: Long,
)

/**
 * Línea de carrito persistida localmente con índice único compuesto `(catalogItemId, modality)`.
 */
@Entity(
    tableName = "cart_items",
    indices = [Index(value = ["catalogItemId", "modality"], unique = true)],
)
data class CartItemEntity(
    @PrimaryKey val id: String,
    val catalogItemId: String,
    val modality: String,
    val type: String,
    val title: String,
    val meta: String,
    val unitPrice: Double,
    val quantity: Int,
    val weightKg: Double,
    val isVirtual: Boolean,
    /** Momento de alta de la línea: fija un orden estable del carrito entre reinicios (migración 1→2). */
    @ColumnInfo(name = "added_at_epoch_ms", defaultValue = "0") val addedAtEpochMs: Long = 0L,
)

/**
 * Pedido confirmado resguardado localmente para consulta de trazabilidad offline.
 */
@Entity(tableName = "cached_orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val code: String,
    val dateLabel: String,
    val statusName: String,
    val courierLabel: String,
    val subtotalClp: Int,
    val shippingClp: Int,
    val totalClp: Int,
    val itemsSummary: String = "",
)
