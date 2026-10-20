// @pca:start
// @id(feature.cart.data.repo)
// @kind(service)
// @limit(lines: 45)
// @contract(repo: observeItems()
// @relates(feature.cart.model)
// @relates(feature.cart.data.inmemory)
// @desc(Contrato del repositorio del carrito; T14 añadirá la implementación Room sobre la misma interfaz)
// @pca:end
package cl.duoc.iberomuseos.features.cart.data

import cl.duoc.iberomuseos.features.cart.model.CartItem
import kotlinx.coroutines.flow.Flow

/**
 * Contrato de persistencia del carrito (T15 consume la versión en memoria; T14 publica Room).
 *
 * La clave de mutación es [id] de la línea ([CartItem.id]); el repositorio garantiza que
 * la cantidad nunca baja de 1 (para bajar a cero el usuario debe eliminar la línea).
 */
interface CartRepository {

    /** Emite la lista completa del carrito cada vez que cambia. */
    fun observeItems(): Flow<List<CartItem>>

    /** Agrega un ítem; si ya existe la línea ([id]), incrementa su cantidad. */
    suspend fun addItem(item: CartItem)

    /** Fija la cantidad de la línea [id] al valor [quantity] (mínimo 1). */
    suspend fun setQuantity(id: String, quantity: Int)

    /** Elimina la línea [id]. No falla si la línea no existe (idempotente). */
    suspend fun remove(id: String)

    /** Vacía el carrito completo. */
    suspend fun clear()
}
