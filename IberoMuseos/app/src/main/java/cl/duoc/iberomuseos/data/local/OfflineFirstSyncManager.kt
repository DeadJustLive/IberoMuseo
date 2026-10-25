// @pca:start
// @id(data.local.sync)
// @kind(service)
// @limit(lines: 165)
// @contract(sync: OfflineFirstSyncManager(init, syncCatalogIfNeeded)
// @relates(data.local.db)
// @relates(data.local.daos)
// @relates(data.local.entities)
// @relates(feature.cart.model)
// @relates(feature.catalog.sampledata)
// @relates(feature.orders.sampledata)
// @desc(Gestor Offline-First con sincronizacion de Room y tienda reactiva del carrito con SQLite SSOT)
// @pca:end
package cl.duoc.iberomuseos.data.local

import android.content.Context
import cl.duoc.iberomuseos.features.cart.data.CartRepository
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

/**
 * Almacén reactivo global del carrito con Room SQLite (`CartLocalDao`) como única fuente de verdad.
 */
object CartSessionStore : CartRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var cartDao: CartLocalDao? = null

    private val _itemsFlow = MutableStateFlow<List<CartItem>>(emptyList())
    val itemsFlow: StateFlow<List<CartItem>> = _itemsFlow.asStateFlow()

    val totalCountFlow: StateFlow<Int> = _itemsFlow
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(scope, SharingStarted.Eagerly, 0)

    fun attachDao(dao: CartLocalDao) {
        cartDao = dao
        scope.launch {
            dao.observeCart().collect { entities ->
                _itemsFlow.value = entities.map { it.toDomain() }
            }
        }
    }

    override fun observeItems(): Flow<List<CartItem>> = itemsFlow

    override suspend fun addItem(item: CartItem) {
        val dao = cartDao
        if (dao != null) {
            val modality = if (item.isVirtual) "VIRTUAL" else "PHYSICAL"
            val existing = dao.findByCatalogItem(item.catalogItemId, modality)
            if (existing == null) {
                val maxAllowed = if (item.isVirtual) 1 else item.quantity.coerceIn(1, 20)
                dao.insertIfAbsent(item.copy(quantity = maxAllowed).toEntity(addedAt = System.currentTimeMillis()))
            } else {
                val maxLimit = if (existing.isVirtual) 1 else 20
                val newQty = (existing.quantity + item.quantity).coerceAtMost(maxLimit)
                dao.updateQuantity(existing.id, newQty)
            }
        } else {
            _itemsFlow.update { current ->
                val existing = current.firstOrNull { it.id == item.id || it.catalogItemId == item.catalogItemId }
                val maxLimit = if (item.isVirtual) 1 else 20
                if (existing == null) current + item.copy(quantity = item.quantity.coerceIn(1, maxLimit))
                else current.map { if (it.id == existing.id) it.copy(quantity = (it.quantity + item.quantity).coerceAtMost(maxLimit)) else it }
            }
        }
    }

    fun addCatalogItem(
        catalogItemId: String, title: String, unitPrice: Double, weightKg: Double,
        isVirtual: Boolean, type: String = if (isVirtual) "COURSES" else "MATERIALS",
        meta: String = if (isVirtual) "Modalidad Virtual · 0 kg" else "Despacho físico · $weightKg kg",
    ) {
        scope.launch {
            addItem(CartItem("cart-$catalogItemId", catalogItemId, type, title, meta, unitPrice, 1, if (isVirtual) 0.0 else weightKg, isVirtual, type))
        }
    }

    override suspend fun setQuantity(id: String, quantity: Int) {
        val dao = cartDao
        if (dao != null) {
            val existing = dao.findById(id) ?: return
            val maxLimit = if (existing.isVirtual) 1 else 20
            dao.updateQuantity(id, quantity.coerceIn(1, maxLimit))
        } else {
            _itemsFlow.update { current ->
                current.map { line ->
                    if (line.id == id) {
                        val maxLimit = if (line.isVirtual) 1 else 20
                        line.copy(quantity = quantity.coerceIn(1, maxLimit))
                    } else line
                }
            }
        }
    }

    override suspend fun remove(id: String) {
        val dao = cartDao
        if (dao != null) dao.deleteById(id)
        else _itemsFlow.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun clear() {
        val dao = cartDao
        if (dao != null) dao.clearAll()
        else _itemsFlow.value = emptyList()
    }

    private fun CartItemEntity.toDomain(): CartItem = CartItem(
        id = id, catalogItemId = catalogItemId, type = type, title = title, meta = meta,
        unitPrice = unitPrice, quantity = quantity, weightKg = weightKg, isVirtual = isVirtual, thumbnailGlyph = type,
    )

    private fun CartItem.toEntity(addedAt: Long = System.currentTimeMillis()): CartItemEntity = CartItemEntity(
        id = id, catalogItemId = catalogItemId, modality = if (isVirtual) "VIRTUAL" else "PHYSICAL",
        type = type, title = title, meta = meta, unitPrice = unitPrice, quantity = quantity, weightKg = weightKg,
        isVirtual = isVirtual, addedAtEpochMs = addedAt,
    )
}

/**
 * Orquestador Offline-First (Req #4): verifica si existen actualizaciones antes de sobrescribir Room.
 */
object OfflineFirstSyncManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val CATALOG_SYNC_KEY = "catalog"
    private const val CURRENT_CATALOG_VERSION = "v2026.10.20"

    fun init(context: Context) {
        val db = MuseoDatabase.getInstance(context)
        CartSessionStore.attachDao(db.cartDao())
        CatalogSampleData.attachFavoriteDao(db.favoriteDao())
        OrdersSampleData.attachOrderDao(db.orderDao())
        scope.launch { syncCatalogIfNeeded(db.catalogDao(), CURRENT_CATALOG_VERSION, isOffline = false) }
    }

    suspend fun syncCatalogIfNeeded(
        catalogDao: CatalogLocalDao, remoteVersion: String = CURRENT_CATALOG_VERSION,
        isOffline: Boolean = false, seedItems: List<CatalogItemEntity> = emptyList(),
    ): Boolean {
        val existingCount = catalogDao.count()
        val metadata = catalogDao.getSyncMetadata(CATALOG_SYNC_KEY)
        if (isOffline && existingCount > 0) return false
        if (metadata?.versionHash == remoteVersion && existingCount > 0) return false
        if (seedItems.isNotEmpty()) catalogDao.upsertAll(seedItems)
        catalogDao.upsertMetadata(
            SyncMetadataEntity(CATALOG_SYNC_KEY, remoteVersion, System.currentTimeMillis()),
        )
        return true
    }
}
