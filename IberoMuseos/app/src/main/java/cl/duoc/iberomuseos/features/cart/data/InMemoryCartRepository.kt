// @pca:start
// @id(feature.cart.data.inmemory)
// @kind(service)
// @limit(lines: 70)
// @contract(repo: InMemoryCartRepository(initialItems)
// @relates(feature.cart.data.repo)
// @relates(feature.cart.model)
// @relates(feature.cart.sampledata)
// @desc(Implementación en memoria del repositorio del carrito respaldada por StateFlow, lista para sustituirse por Room en T14)
// @pca:end
package cl.duoc.iberomuseos.features.cart.data

import cl.duoc.iberomuseos.features.cart.model.CartItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Repositorio del carrito con estado en memoria ([MutableStateFlow] + `update` atómico).
 *
 * Es la fuente de verdad del carrito hasta que T14 publique la versión Room: expone el mismo
 * contrato [CartRepository], de modo que el cambio será un swap en el `factory` del ViewModel.
 * La mutación preserva el orden de las líneas para que la UI no reordene el listado.
 */
class InMemoryCartRepository(
    initialItems: List<CartItem> = emptyList(),
) : CartRepository {

    private val _items = MutableStateFlow(initialItems)

    override fun observeItems(): Flow<List<CartItem>> = _items.asStateFlow()

    override suspend fun addItem(item: CartItem) {
        _items.update { current ->
            val existing = current.firstOrNull { it.id == item.id }
            if (existing == null) {
                current + item
            } else {
                current.map { line ->
                    if (line.id == item.id) line.copy(quantity = line.quantity + item.quantity) else line
                }
            }
        }
    }

    override suspend fun setQuantity(id: String, quantity: Int) {
        _items.update { current ->
            current.map { line ->
                if (line.id == id) line.copy(quantity = quantity.coerceAtLeast(1)) else line
            }
        }
    }

    override suspend fun remove(id: String) {
        _items.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun clear() {
        _items.value = emptyList()
    }
}
