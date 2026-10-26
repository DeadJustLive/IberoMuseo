package cl.duoc.iberomuseos.features.orders

import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class OrdersAndCheckoutTest {

    @Before
    fun setUp() {
        OrdersSampleData.resetOrders()
    }

    @Test
    fun testOrdersFlowInitialAndAddOrder() {
        val initialList = OrdersSampleData.ordersFlow.value
        assertEquals(3, initialList.size)

        val manualOrder = OrderSummary(
            id = "test-ord-01",
            code = "#SOL-99999",
            dateLabel = "Hoy",
            status = OrderStatus.PENDING,
            courierLabel = "Chilexpress",
            subtotalClp = 10000,
            shippingClp = 3000,
            totalClp = 13000,
            items = listOf(OrderLineItem("Línea 1", "Físico", 10000)),
        )

        OrdersSampleData.addOrder(manualOrder)
        val updatedList = OrdersSampleData.ordersFlow.value
        assertEquals(4, updatedList.size)
        assertEquals("#SOL-99999", updatedList.first().code)
    }

    @Test
    fun testAdvanceOrderStatuses() {
        val pendingOrder = OrderSummary(
            id = "test-ord-status",
            code = "#SOL-11111",
            dateLabel = "Hoy",
            status = OrderStatus.PENDING,
            courierLabel = "Starken",
            subtotalClp = 5000,
            shippingClp = 2000,
            totalClp = 7000,
            items = emptyList(),
        )
        OrdersSampleData.addOrder(pendingOrder)
        assertEquals(OrderStatus.PENDING, OrdersSampleData.ordersFlow.value.first { it.id == "test-ord-status" }.status)

        OrdersSampleData.advanceOrderStatuses()
        assertEquals(OrderStatus.IN_PROGRESS, OrdersSampleData.ordersFlow.value.first { it.id == "test-ord-status" }.status)

        OrdersSampleData.advanceOrderStatuses()
        assertEquals(OrderStatus.COMPLETED, OrdersSampleData.ordersFlow.value.first { it.id == "test-ord-status" }.status)

        // Completed remains completed
        OrdersSampleData.advanceOrderStatuses()
        assertEquals(OrderStatus.COMPLETED, OrdersSampleData.ordersFlow.value.first { it.id == "test-ord-status" }.status)
    }

    @Test
    fun testCartClearAndOrderIntegration() = runBlocking {
        CartSessionStore.addItem(
            CartItem(
                id = "cart-test-item",
                catalogItemId = "material-001",
                type = "MATERIAL",
                title = "Papel Japón",
                meta = "100 pliegos",
                unitPrice = 28000.0,
                quantity = 1,
                weightKg = 1.2,
                isVirtual = false,
                thumbnailGlyph = "MATERIAL",
            )
        )
        assertTrue(CartSessionStore.itemsFlow.value.isNotEmpty())

        val orderCode = "#SOL-55555"
        val order = OrderSummary(
            id = "order-integration",
            code = orderCode,
            dateLabel = "Hoy · Recién creada",
            status = OrderStatus.PENDING,
            courierLabel = "Starken Nacional",
            subtotalClp = 28000,
            shippingClp = 4070,
            totalClp = 32070,
            items = listOf(OrderLineItem("Papel Japón", "Físico", 28000)),
        )

        OrdersSampleData.addOrder(order)
        CartSessionStore.clear()

        // Cart is cleared
        assertTrue(CartSessionStore.itemsFlow.value.isEmpty())

        // Order is at the top of ordersFlow
        assertEquals(orderCode, OrdersSampleData.ordersFlow.value.first().code)
        assertEquals(32070, OrdersSampleData.ordersFlow.value.first().totalClp)
    }
}
