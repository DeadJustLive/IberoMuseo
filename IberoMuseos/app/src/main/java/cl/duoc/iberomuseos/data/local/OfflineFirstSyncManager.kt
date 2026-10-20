// @pca:start
// @id(data.local.sync)
// @kind(service)
// @limit(lines: 150)
// @contract(sync: OfflineFirstSyncManager(init, syncCatalogIfNeeded)
// @relates(data.local.db)
// @relates(data.local.daos)
// @relates(data.local.entities)
// @relates(feature.cart.model)
// @relates(feature.cart.sampledata)
// @desc(Gestor Offline-First con verificacion de version de catalogo en Room y tienda reactiva compartida de carrito)
// @pca:end
package cl.duoc.iberomuseos.data.local

import android.content.Context
import cl.duoc.iberomuseos.features.cart.data.CartRepository
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.model.CartItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Almacén reactivo global del carrito sincronizado con Room (`CartLocalDao`).
 */
object CartSessionStore : CartRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var cartDao: CartLocalDao? = null

    private val _itemsFlow = MutableStateFlow(CartSampleData.items)
    val itemsFlow: StateFlow<List<CartItem>> = _itemsFlow.asStateFlow()

    val totalCountFlow: StateFlow<Int> = _itemsFlow
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(scope, SharingStarted.Eagerly, CartSampleData.items.sumOf { it.quantity })

    fun attachDao(dao: CartLocalDao) {
        cartDao = dao
        scope.launch {
            if (dao.count() == 0) {
                dao.upsertAll(_itemsFlow.value.map { it.toEntity() })
            }
        }
    }

    override fun observeItems(): Flow<List<CartItem>> = itemsFlow

    override suspend fun addItem(item: CartItem) {
        _itemsFlow.update { current ->
            val existing = current.firstOrNull { it.id == item.id || it.catalogItemId == item.catalogItemId }
            val next = if (existing == null) {
                current + item
            } else {
                current.map { line ->
                    if (line.id == existing.id) line.copy(quantity = line.quantity + item.quantity) else line
                }
            }
            persistSnapshot(next)
            next
        }
    }

    fun addCatalogItem(
        catalogItemId: String,
        title: String,
        unitPrice: Double,
        weightKg: Double,
        isVirtual: Boolean,
        type: String = if (isVirtual) "COURSES" else "MATERIALS",
        meta: String = if (isVirtual) "Modalidad Virtual · 0 kg" else "Despacho físico · $weightKg kg",
    ) {
        scope.launch {
            addItem(CartItem("cart-$catalogItemId", catalogItemId, type, title, meta, unitPrice, 1, if (isVirtual) 0.0 else weightKg, isVirtual, type))
        }
    }

    override suspend fun setQuantity(id: String, quantity: Int) {
        _itemsFlow.update { current ->
            val next = current.map { line -> if (line.id == id) line.copy(quantity = quantity.coerceAtLeast(1)) else line }
            persistSnapshot(next)
            next
        }
    }

    override suspend fun remove(id: String) {
        _itemsFlow.update { current ->
            scope.launch { cartDao?.deleteById(id) }
            current.filterNot { it.id == id }
        }
    }

    override suspend fun clear() {
        _itemsFlow.value = emptyList()
        scope.launch { cartDao?.clearAll() }
    }

    private fun persistSnapshot(items: List<CartItem>) {
        scope.launch { cartDao?.upsertAll(items.map { it.toEntity() }) }
    }

    private fun CartItem.toEntity(): CartItemEntity = CartItemEntity(
        id = id, catalogItemId = catalogItemId, modality = if (isVirtual) "VIRTUAL" else "PHYSICAL",
        type = type, title = title, meta = meta, unitPrice = unitPrice, quantity = quantity, weightKg = weightKg, isVirtual = isVirtual,
    )
}

/**
 * Orquestador Offline-First (Req #4): verifica si existen actualizaciones antes de sobrescribir Room
 * y permite consultar el catálogo y pedidos aún sin conexión a internet.
 */
object OfflineFirstSyncManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private const val CATALOG_SYNC_KEY = "catalog"
    private const val CURRENT_CATALOG_VERSION = "v2026.10.20"

    fun init(context: Context) {
        val db = MuseoDatabase.getInstance(context)
        CartSessionStore.attachDao(db.cartDao())
        scope.launch { syncCatalogIfNeeded(db.catalogDao(), CURRENT_CATALOG_VERSION, isOffline = false) }
    }

    suspend fun syncCatalogIfNeeded(
        catalogDao: CatalogLocalDao,
        remoteVersion: String = CURRENT_CATALOG_VERSION,
        isOffline: Boolean = false,
        seedItems: List<CatalogItemEntity> = emptyList(),
    ): Boolean {
        val existingCount = catalogDao.count()
        val metadata = catalogDao.getSyncMetadata(CATALOG_SYNC_KEY)
        if (isOffline && existingCount > 0) return false
        if (metadata?.versionHash == remoteVersion && existingCount > 0) return false
        if (seedItems.isNotEmpty()) {
            catalogDao.upsertAll(seedItems)
        }
        catalogDao.upsertMetadata(
            SyncMetadataEntity(
                key = CATALOG_SYNC_KEY,
                versionHash = remoteVersion,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
        return true
    }
}
