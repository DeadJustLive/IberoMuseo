package cl.duoc.iberomuseos.features.cart

import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.cart.model.toTotals
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class CartSessionStoreTest {

    @Before
    fun setUp() = runBlocking {
        CartSessionStore.clear()
        delay(50L)
    }

    @Test
    fun `carrito inicia vacio sin datos semilla artificiales`() = runBlocking {
        val items = CartSessionStore.itemsFlow.value
        assertTrue("El carrito debe iniciar vacio", items.isEmpty())
        delay(30L)
        assertEquals(0, CartSessionStore.totalCountFlow.value)
    }

    @Test
    fun `agregar curso virtual restringe la cantidad a maximo 1`() = runBlocking {
        val course = CartItem(
            id = "cart-course-001",
            catalogItemId = "course-001",
            type = "COURSES",
            title = "Curso Museografía",
            meta = "Modalidad Virtual · 0 kg",
            unitPrice = 45000.0,
            quantity = 1,
            weightKg = 0.0,
            isVirtual = true,
            thumbnailGlyph = "COURSES",
        )
        CartSessionStore.addItem(course)
        CartSessionStore.addItem(course) // intento de duplicar

        val items = CartSessionStore.itemsFlow.value
        assertEquals(1, items.size)
        assertEquals("Un curso virtual no puede tener mas de 1 unidad", 1, items.first().quantity)
    }

    @Test
    fun `agregar producto fisico permite hasta 20 unidades`() = runBlocking {
        val material = CartItem(
            id = "cart-mat-001",
            catalogItemId = "material-001",
            type = "MATERIALS",
            title = "Papel Japón",
            meta = "Despacho físico · 1.2 kg",
            unitPrice = 28000.0,
            quantity = 15,
            weightKg = 1.2,
            isVirtual = false,
            thumbnailGlyph = "MATERIALS",
        )
        CartSessionStore.addItem(material)
        assertEquals(15, CartSessionStore.itemsFlow.value.first().quantity)

        // Incrementar más de 20 debe topar en 20
        CartSessionStore.setQuantity(material.id, 25)
        assertEquals(20, CartSessionStore.itemsFlow.value.first().quantity)
    }

    @Test
    fun `eliminar y vaciar carrito funcionan correctamente`() = runBlocking {
        val item = CartItem(
            id = "cart-mat-002",
            catalogItemId = "material-002",
            type = "MATERIALS",
            title = "Kit Textil",
            meta = "Despacho físico · 1.1 kg",
            unitPrice = 32000.0,
            quantity = 2,
            weightKg = 1.1,
            isVirtual = false,
            thumbnailGlyph = "MATERIALS",
        )
        CartSessionStore.addItem(item)
        assertFalse(CartSessionStore.itemsFlow.value.isEmpty())

        CartSessionStore.remove(item.id)
        assertTrue(CartSessionStore.itemsFlow.value.isEmpty())

        CartSessionStore.addItem(item)
        CartSessionStore.clear()
        assertTrue(CartSessionStore.itemsFlow.value.isEmpty())
    }

    @Test
    fun `toTotals aplica descuento institucional y por rol correctamente`() {
        val items = listOf(
            CartItem(
                id = "cart-mat-001",
                catalogItemId = "item-001",
                type = "MATERIALS",
                title = "Papel Japón",
                meta = "1 kg",
                unitPrice = 10000.0,
                quantity = 2,
                weightKg = 1.0,
                isVirtual = false,
                thumbnailGlyph = "MATERIALS",
            ),
        )
        // Subtotal = 20000. Descuento 20% (Estudiante) = 4000. Envio = 3000. Total = 19000
        val totals = items.toTotals(
            shippingCost = 3000,
            courierName = "Starken",
            discountPercentage = 20,
            roleBadge = "Estudiante Activo",
        )
        assertEquals(20000.0, totals.subtotal, 0.01)
        assertEquals(4000.0, totals.discountAmount, 0.01)
        assertEquals(20, totals.discountPercentage)
        assertEquals("Estudiante Activo", totals.roleBadge)
        assertEquals(19000.0, totals.total, 0.01)
    }
}
