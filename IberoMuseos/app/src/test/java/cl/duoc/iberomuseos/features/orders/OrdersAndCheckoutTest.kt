package cl.duoc.iberomuseos.features.orders

import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OrdersAndCheckoutTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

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

    @Test
    fun testCheckoutViewModelConfirmPaymentCreatesRealOrder() = runBlocking {
        val vm = CheckoutViewModel(this, backendApi = null)
        val cartItems = listOf(
            CartItem(
                id = "c1",
                catalogItemId = "item1",
                type = "MATERIAL",
                title = "Set Pinceles",
                meta = "Pelo marta",
                unitPrice = 12000.0,
                quantity = 2,
                weightKg = 0.35,
                isVirtual = false,
                thumbnailGlyph = "MATERIAL",
            ),
            CartItem(
                id = "c2",
                catalogItemId = "item2",
                type = "COURSE",
                title = "Curso Conservación",
                meta = "Online",
                unitPrice = 25000.0,
                quantity = 1,
                weightKg = 0.0,
                isVirtual = true,
                thumbnailGlyph = "COURSE",
            )
        )

        vm.setShippingQuote("Starken Express", 4000, 49000)
        vm.confirmPayment(context = null, processingDelayMs = 0L, cartItems = cartItems)

        delay(50L) // Wait for viewModelScope launch
        val state = vm.uiState.value
        assertTrue(state is CheckoutUiState.Confirmed)

        val latestOrder = OrdersSampleData.ordersFlow.value.first()
        assertTrue(latestOrder.code.startsWith("#SOL-"))
        assertTrue(latestOrder.dateLabel.contains("Hoy · Recién creada (2 ítems)"))
        assertEquals(2, latestOrder.items.size)
        assertEquals("Set Pinceles (x2)", latestOrder.items[0].title)
        assertTrue(latestOrder.items[0].modalityLabel.contains("Físico · 0.7 kg"))
        assertEquals(24000, latestOrder.items[0].priceClp)

        assertEquals("Curso Conservación (x1)", latestOrder.items[1].title)
        assertEquals("Virtual · 0 kg", latestOrder.items[1].modalityLabel)
        assertEquals(25000, latestOrder.items[1].priceClp)
    }

    @Test
    fun testConnectivityObserverOfflineAndManualReconnect() = runBlocking {
        ConnectivityObserver.setSimulatedOffline(true)
        delay(20L)
        assertTrue(ConnectivityObserver.isOfflineFlow.value)

        ConnectivityObserver.triggerManualReconnect()
        delay(50L)
        assertFalse(ConnectivityObserver.isOfflineFlow.value)
    }
}
