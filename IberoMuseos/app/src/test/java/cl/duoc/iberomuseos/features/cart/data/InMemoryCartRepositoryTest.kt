// ================================================================================================
// Prueba Unitaria: Verificación del Repositorio de Carrito en Memoria con Kotest y Coroutines Test
// Archivo   : InMemoryCartRepositoryTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica las operaciones CRUD de InMemoryCartRepository (agregar, incrementar,
//             fijar cantidad mínima, eliminar y vaciar) sobre StateFlow.
// ================================================================================================
package cl.duoc.iberomuseos.features.cart.data

import cl.duoc.iberomuseos.features.cart.model.CartItem
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

// ================================================================================================
// Clase     : InMemoryCartRepositoryTest
// Propósito : Agrupa las pruebas unitarias del contrato CartRepository en memoria.
// ================================================================================================
class InMemoryCartRepositoryTest {

    private val libroEjemplo = CartItem(
        id = "PUB-001",
        catalogItemId = "PUB-001",
        type = "PUBLICATIONS",
        title = "Manual de Museología",
        meta = "Tapa blanda",
        unitPrice = 19990.0,
        quantity = 1,
        weightKg = 0.6,
        isVirtual = false,
        thumbnailGlyph = "📖",
    )

    // --------------------------------------------------------------------------------------------
    // Prueba    : addItem agrega una nueva línea y acumula cantidad si el id ya existe
    // Verifica  : que al agregar dos veces el mismo id se conserve 1 línea con cantidad sumada.
    // --------------------------------------------------------------------------------------------
    @Test
    fun addItem_agregaYAcumulaCantidadSiExiste() = runTest {
        // Preparar: repositorio vacío
        val repository = InMemoryCartRepository()

        // Actuar: agregar el mismo ítem dos veces
        repository.addItem(libroEjemplo)
        repository.addItem(libroEjemplo.copy(quantity = 2))

        // Verificar: una sola línea con cantidad 3
        val items = repository.observeItems().first()
        items shouldHaveSize 1
        items.first().quantity shouldBe 3
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : setQuantity garantiza cantidad mínima de 1
    // Verifica  : que al pasar 0 o negativo, el repositorio fuerce quantity = 1.
    // --------------------------------------------------------------------------------------------
    @Test
    fun setQuantity_garantizaCantidadMinimaUno() = runTest {
        // Preparar: repositorio con un ítem
        val repository = InMemoryCartRepository(initialItems = listOf(libroEjemplo))

        // Actuar: intentar fijar cantidad 0
        repository.setQuantity(id = "PUB-001", quantity = 0)

        // Verificar: se mantiene en 1
        val items = repository.observeItems().first()
        items.first().quantity shouldBe 1
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : remove y clear eliminan líneas del carrito de forma idempotente
    // Verifica  : que remove elimine el id indicado y clear deje la lista vacía.
    // --------------------------------------------------------------------------------------------
    @Test
    fun removeYClear_limpianElCarrito() = runTest {
        // Preparar: repositorio con dos ítems
        val otroItem = libroEjemplo.copy(id = "CUR-001", catalogItemId = "CUR-001", isVirtual = true, weightKg = 0.0)
        val repository = InMemoryCartRepository(initialItems = listOf(libroEjemplo, otroItem))

        // Actuar: eliminar uno
        repository.remove("PUB-001")
        val trasRemove = repository.observeItems().first()

        // Verificar: queda solo CUR-001
        trasRemove shouldHaveSize 1
        trasRemove.first().id shouldBe "CUR-001"

        // Actuar: vaciar carrito
        repository.clear()

        // Verificar: lista vacía
        repository.observeItems().first().shouldBeEmpty()
    }
}
