package cl.duoc.iberomuseos.core

import cl.duoc.iberomuseos.core.i18n.AppLanguage
import cl.duoc.iberomuseos.core.i18n.AppTranslations
import cl.duoc.iberomuseos.core.network.api.AuthResponseDto
import cl.duoc.iberomuseos.core.network.api.AuthUserDto
import cl.duoc.iberomuseos.core.network.api.CreateOrderRequestDto
import cl.duoc.iberomuseos.core.network.api.FlowPaymentCreateRequestDto
import cl.duoc.iberomuseos.core.network.api.FlowPaymentCreateResponseDto
import cl.duoc.iberomuseos.core.network.api.FlowPaymentStatusDto
import cl.duoc.iberomuseos.core.network.api.LoginRequestDto
import cl.duoc.iberomuseos.core.network.api.OrderItemRequestDto
import cl.duoc.iberomuseos.core.network.api.RegisterRequestDto
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.network.api.RemoteMuseumDto
import cl.duoc.iberomuseos.core.network.api.RemoteOrderDto
import cl.duoc.iberomuseos.core.network.api.UpdateOrderStatusRequestDto
import cl.duoc.iberomuseos.core.network.external.ArticArtworkDto
import cl.duoc.iberomuseos.core.network.external.ArticArtworksResponseDto
import cl.duoc.iberomuseos.core.network.external.ExchangeRateResponseDto
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.data.InMemoryCartRepository
import cl.duoc.iberomuseos.features.cart.viewmodel.CartViewModel
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.ui.OrdersUiState
import cl.duoc.iberomuseos.features.orders.viewmodel.OrdersViewModel
import cl.duoc.iberomuseos.features.shipping.ui.ShippingLabScenario
import cl.duoc.iberomuseos.features.shipping.ui.ShippingUiState
import cl.duoc.iberomuseos.features.shipping.viewmodel.ShippingViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CoreAndUtilsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `AppTranslations resuelve todos los idiomas soportados`() {
        AppLanguage.entries.forEach { lang ->
            val strings = AppTranslations.forLanguage(lang)
            assertTrue(strings.home.brandName.isNotBlank())
            assertTrue(strings.shell.navHome.isNotBlank())
        }
        assertEquals("Inicio", AppTranslations.forLanguage(AppLanguage.ES).shell.navHome)
    }

    @Test
    fun `ShippingViewModel cubre todos los escenarios de laboratorio y seleccion de courier`() {
        val vm = ShippingViewModel()
        vm.applyScenario(ShippingLabScenario.MIXED_2KG)
        assertTrue(vm.uiState.value is ShippingUiState.Success)

        vm.applyScenario(ShippingLabScenario.HEAVY_18KG)
        assertTrue(vm.uiState.value is ShippingUiState.Success)

        vm.applyScenario(ShippingLabScenario.VIRTUAL_0KG)
        assertTrue((vm.uiState.value as ShippingUiState.Success).isVirtualOnly)

        vm.applyScenario(ShippingLabScenario.EXCEEDED_60KG)
        assertTrue((vm.uiState.value as ShippingUiState.Success).allRestricted)

        vm.applyScenario(ShippingLabScenario.MIXED_2KG)
        val availableId = (vm.uiState.value as ShippingUiState.Success).quotes.first { it.isAvailable }.id
        vm.onSelectCourier(availableId)
        assertEquals(availableId, (vm.uiState.value as ShippingUiState.Success).selectedCourierId)
    }

    @Test
    fun `CartViewModel onContinue, onUndoRemove y onClear ejecutan transiciones correctamente`() = runTest {
        val repo = InMemoryCartRepository(CartSampleData.items)
        val vm = CartViewModel(repo)
        advanceUntilIdle()

        val firstId = (vm.uiState.value as cl.duoc.iberomuseos.features.cart.ui.CartUiState.Success).items.first().id
        vm.onRemove(firstId)
        vm.onUndoRemove()
        var confirmed = false
        vm.onContinue { confirmed = true }
        advanceUntilIdle()
        assertTrue(confirmed)

        vm.onClear()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is cl.duoc.iberomuseos.features.cart.ui.CartUiState.Empty)
    }

    @Test
    fun `CheckoutViewModel maneja error simulado y retryPayment`() {
        val vm = CheckoutViewModel(kotlinx.coroutines.CoroutineScope(Dispatchers.Unconfined), backendApi = null)
        vm.toggleSimulateGatewayError(true)
        vm.confirmPayment(context = null, processingDelayMs = 0L, cartItems = emptyList())
        assertTrue(vm.uiState.value is CheckoutUiState.PaymentError)

        vm.retryPayment(context = null, processingDelayMs = 0L, cartItems = emptyList())
        assertTrue(vm.uiState.value is CheckoutUiState.Confirmed)
    }

    @Test
    fun `OrdersViewModel selectOrder, dismissDetail y OrdersSampleData advanceOrderStatuses`() {
        OrdersSampleData.resetOrders()
        OrdersSampleData.advanceOrderStatuses()
        val vm = OrdersViewModel(mockk(), Dispatchers.Unconfined)
        val first = (vm.uiState.value as OrdersUiState.Success).orders.first()
        vm.selectOrder(first)
        assertNotNull((vm.uiState.value as OrdersUiState.Success).selectedOrder)

        vm.dismissDetail()
        assertNull((vm.uiState.value as OrdersUiState.Success).selectedOrder)
    }

    @Test
    fun `DTOs de red y APIs externas conservan valores por defecto y mapeo`() {
        val login = LoginRequestDto("a@b.cl", "123456")
        val reg = RegisterRequestDto(nombre = "Test", email = "a@b.cl", password = "123", rol = "STUDENT")
        val user = AuthUserDto(id = 1L, nombre = "Test", email = "a@b.cl", rol = "STUDENT", discountPercentage = 20)
        val authResp = AuthResponseDto(token = "t", usuario = user, mensaje = "ok")
        val cat = RemoteCatalogItemDto(id = 1L, code = "CUR-001", name = "Curso", priceClp = 1000)
        val mus = RemoteMuseumDto(id = "CL-MNBA", name = "MNBA", country = "Chile")
        val itemReq = OrderItemRequestDto(nombre = "Item", cantidad = 1, precio = 1000L, subtotal = 1000L)
        val orderReq = CreateOrderRequestDto(idempotencyKey = "k", cliente = "C", email = "a@b.cl", tipoEntrega = "VIRTUAL", courierLabel = "Digital", totalWeightKg = 0.0, subtotal = 1000L, descuento = 0L, costoEnvio = 0L, total = 1000L, items = listOf(itemReq))
        val orderDto = RemoteOrderDto(id = 1L, trackingCode = "SOL-1", estado = "PENDIENTE")
        val patch = UpdateOrderStatusRequestDto("EN_PROCESO")
        val flowReq = FlowPaymentCreateRequestDto("k", "SOL-1", "Pago", 1000L, "a@b.cl")
        val flowResp = FlowPaymentCreateResponseDto(success = true, orderId = "SOL-1")
        val flowStatus = FlowPaymentStatusDto(success = true, status = "completed")
        val art = ArticArtworkDto(id = 1L, title = "Art", imageId = "img1")
        val artResp = ArticArtworksResponseDto(data = listOf(art))
        val fxResp = ExchangeRateResponseDto(result = "success", rates = mapOf("USD" to 0.001))

        assertEquals("a@b.cl", login.email)
        assertEquals("STUDENT", reg.rol)
        assertEquals("ok", authResp.mensaje)
        assertEquals("CUR-001", cat.code)
        assertEquals("CL-MNBA", mus.id)
        assertEquals("k", orderReq.idempotencyKey)
        assertEquals("SOL-1", orderDto.trackingCode)
        assertEquals("EN_PROCESO", patch.newStatus)
        assertEquals("SOL-1", flowReq.orderId)
        assertTrue(flowResp.success)
        assertEquals("completed", flowStatus.status)
        assertTrue(art.buildThumbnailUrl()!!.contains("img1"))
        assertEquals(1, artResp.data.size)
        assertEquals("CLP", fxResp.baseCode)
    }
}
