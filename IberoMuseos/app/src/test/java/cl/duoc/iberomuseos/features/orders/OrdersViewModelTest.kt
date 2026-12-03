package cl.duoc.iberomuseos.features.orders

import cl.duoc.iberomuseos.core.network.api.FlowPaymentCreateResponseDto
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteOrderDto
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.ui.OrdersSimulationScenario
import cl.duoc.iberomuseos.features.orders.ui.OrdersUiState
import cl.duoc.iberomuseos.features.orders.viewmodel.OrdersViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class OrdersViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val backendApi: IberoMuseosApiService = mockk()

    @Before
    fun resetOrders() {
        UserSessionStore.clearSession(asGuest = true)
        OrdersSampleData.resetOrders()
    }

    @After
    fun tearDown() {
        UserSessionStore.resetAllToDefaults()
    }

    @Test
    fun `CheckoutViewModel confirma pago llamando a Flow y Orders en backendApi`() {
        coEvery { backendApi.createFlowPayment(any()) } returns FlowPaymentCreateResponseDto(
            success = true,
            paymentToken = "tok-123",
            orderId = "SOL-TEST",
        )
        coEvery { backendApi.createOrder(any(), any()) } returns RemoteOrderDto(
            id = 99L,
            trackingCode = "SOL-TEST",
            estado = "PENDIENTE",
        )

        val vm = CheckoutViewModel(kotlinx.coroutines.CoroutineScope(Dispatchers.Unconfined), backendApi, Dispatchers.Unconfined)
        vm.setShippingQuote("Starken", 3500, 20000, discountPercentage = 20, discountBadge = "Estudiante")
        vm.selectPaymentMethod(PaymentMethod.entries.first())
        vm.confirmPayment(context = null, processingDelayMs = 0L, cartItems = emptyList())

        assertTrue(vm.uiState.value is CheckoutUiState.Confirmed)
        coVerify(exactly = 1) { backendApi.createFlowPayment(any()) }
        coVerify(exactly = 1) { backendApi.createOrder(any(), any()) }

        vm.toggleSimulateGatewayError(true)
        vm.backToForm()
        assertTrue(vm.uiState.value is CheckoutUiState.Form)
    }

    @Test
    fun `syncWithBackend mapea ordenes remotas al UiState`() {
        coEvery { backendApi.getOrders() } returns listOf(
            RemoteOrderDto(
                id = 10L,
                trackingCode = "SOL-1010",
                courierLabel = "Chilexpress",
                subtotal = 20000L,
                costoEnvio = 4200L,
                total = 24200L,
                estado = "EN_PROCESO",
            )
        )

        val vm = OrdersViewModel(backendApi, Dispatchers.Unconfined)
        vm.syncWithBackend()

        val state = vm.uiState.value
        assertTrue(state is OrdersUiState.Success)
        val first = (state as OrdersUiState.Success).orders.first()
        assertEquals("#SOL-1010", first.code)
        assertEquals(OrderStatus.IN_PROGRESS, first.status)
        coVerify(atLeast = 1) { backendApi.getOrders() }
    }

    @Test
    fun `updateRemoteStatus y deleteRemoteOrder llaman endpoints PATCH y DELETE`() {
        val dto = RemoteOrderDto(id = 5L, trackingCode = "SOL-1005", estado = "ENTREGADO")
        coEvery { backendApi.updateOrderStatus(5L, any()) } returns dto
        coEvery { backendApi.deleteOrder(5L) } returns mapOf("deleted" to true)
        coEvery { backendApi.getOrders() } returns listOf(dto)

        val vm = OrdersViewModel(backendApi, Dispatchers.Unconfined)
        vm.updateRemoteStatus(5L, "ENTREGADO")
        vm.deleteRemoteOrder(5L)

        coVerify(exactly = 1) { backendApi.updateOrderStatus(5L, any()) }
        coVerify(exactly = 1) { backendApi.deleteOrder(5L) }
    }

    @Test
    fun `escenarios de simulacion offline y empty funcionan correctamente`() {
        val vm = OrdersViewModel(backendApi, Dispatchers.Unconfined)
        vm.applyScenario(OrdersSimulationScenario.EMPTY)
        assertTrue(vm.uiState.value is OrdersUiState.Empty)

        vm.applyScenario(OrdersSimulationScenario.OFFLINE_ERROR)
        assertTrue(vm.uiState.value is OrdersUiState.Error)
    }
}
