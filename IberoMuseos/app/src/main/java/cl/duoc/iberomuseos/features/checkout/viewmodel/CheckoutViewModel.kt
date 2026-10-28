// @pca:start
// @id(feature.checkout.viewmodel)
// @kind(viewmodel)
// @limit(lines: 175)
// @contract(viewmodel: CheckoutViewModel(uiState, setShippingQuote, selectPaymentMethod, toggleSimulateGatewayError, confirmPayment, retryPayment, backToForm)
// @relates(feature.checkout.state)
// @relates(feature.checkout.model)
// @relates(feature.cart.model)
// @relates(feature.orders.sampledata)
// @relates(feature.orders.model)
// @relates(core.notification.helper)
// @relates(data.local.sync)
// @desc(ViewModel de pasarela de pago con persistencia Room, notificacion local y vaciado de carrito)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.notification.MuseoNotificationHelper
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Gestiona el flujo de pago, llave de idempotencia UUID v4 (EC-04) y alta en Mis Solicitudes.
 */
class CheckoutViewModel(
    private val externalScope: kotlinx.coroutines.CoroutineScope? = null,
) : ViewModel() {
    private val activeScope: kotlinx.coroutines.CoroutineScope get() = externalScope ?: viewModelScope

    private var lastFormState = CheckoutUiState.Form(
        transactionUuid = UUID.randomUUID().toString(),
    )

    private val _uiState = MutableStateFlow<CheckoutUiState>(lastFormState)
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun setShippingQuote(
        courierName: String,
        shippingCostClp: Int,
        itemsSubtotalClp: Int = 22990,
        discountPercentage: Int = 0,
        discountBadge: String = "",
    ) {
        val current = _uiState.value
        if (current is CheckoutUiState.Form) {
            val discountClp = if (discountPercentage > 0) ((itemsSubtotalClp * discountPercentage) / 100) else 0
            val updated = current.copy(
                itemsSubtotalClp = itemsSubtotalClp,
                courierName = courierName,
                shippingCostClp = shippingCostClp,
                discountClp = discountClp,
                discountBadge = discountBadge,
                totalClp = (itemsSubtotalClp - discountClp + shippingCostClp).coerceAtLeast(0),
            )
            lastFormState = updated
            _uiState.value = updated
        }
    }

    fun selectPaymentMethod(method: PaymentMethod) {
        val current = _uiState.value
        if (current is CheckoutUiState.Form) {
            val updated = current.copy(selectedMethod = method)
            lastFormState = updated
            _uiState.value = updated
        }
    }

    fun toggleSimulateGatewayError(enabled: Boolean) {
        val current = _uiState.value
        if (current is CheckoutUiState.Form) {
            val updated = current.copy(simulateGatewayError = enabled)
            lastFormState = updated
            _uiState.value = updated
        }
    }

    fun confirmPayment(
        context: Context? = null,
        processingDelayMs: Long = 1000L,
        cartItems: List<CartItem> = CartSessionStore.itemsFlow.value,
    ) {
        if (_uiState.value is CheckoutUiState.Processing) return
        val form = lastFormState
        _uiState.value = CheckoutUiState.Processing(transactionUuid = form.transactionUuid)

        activeScope.launch {
            if (processingDelayMs > 0L) delay(processingDelayMs)
            if (form.simulateGatewayError) {
                _uiState.value = CheckoutUiState.PaymentError(
                    errorCode = "GATEWAY_TIMEOUT (504)",
                    message = "Tu solicitud no ha sido cobrada ni perdida. Puedes reintentar de forma segura con el mismo identificador de transacción.",
                    transactionUuid = form.transactionUuid,
                )
            } else {
                val orderCode = "#SOL-${(10000..99999).random()}"
                val lineItems = if (cartItems.isNotEmpty()) {
                    cartItems.map { item ->
                        OrderLineItem(
                            title = "${item.title} (x${item.quantity})",
                            modalityLabel = if (item.isVirtual) "Virtual · 0 kg" else "Físico · ${formatWeight(item.lineWeightKg)} kg",
                            priceClp = item.lineTotal.toInt(),
                        )
                    }
                } else {
                    listOf(
                        OrderLineItem(
                            title = "Pedido Museológico Confirmado",
                            modalityLabel = "Patrimonio & Catálogo",
                            priceClp = form.itemsSubtotalClp,
                        ),
                    )
                }
                val newOrder = OrderSummary(
                    id = "order-${form.transactionUuid.take(8)}",
                    code = orderCode,
                    dateLabel = "Hoy · Recién creada (${lineItems.size} ítems)",
                    status = OrderStatus.PENDING,
                    courierLabel = form.courierName,
                    subtotalClp = form.itemsSubtotalClp,
                    shippingClp = form.shippingCostClp,
                    totalClp = form.totalClp,
                    items = lineItems,
                )
                OrdersSampleData.addOrder(newOrder)
                CartSessionStore.clear()
                context?.let { ctx ->
                    MuseoNotificationHelper.notifyOrderAdvance(
                        ctx,
                        "Tu solicitud $orderCode ha sido ingresada correctamente.",
                    )
                }
                _uiState.value = CheckoutUiState.Confirmed(
                    orderCode = orderCode,
                    totalClp = form.totalClp,
                    courierName = form.courierName,
                    paymentMethod = form.selectedMethod,
                    transactionUuid = form.transactionUuid,
                )
            }
        }
    }

    fun retryPayment(
        context: Context? = null,
        processingDelayMs: Long = 900L,
        cartItems: List<CartItem> = CartSessionStore.itemsFlow.value,
    ) {
        lastFormState = lastFormState.copy(simulateGatewayError = false)
        confirmPayment(context = context, processingDelayMs = processingDelayMs, cartItems = cartItems)
    }

    fun backToForm() {
        _uiState.value = lastFormState
    }

    private fun formatWeight(weightKg: Double): String {
        val scaled = (weightKg * 100.0).roundToInt()
        val (intPart, dec) = scaled / 100 to scaled % 100
        return if (dec == 0) "$intPart" else if (dec % 10 == 0) "$intPart.${dec / 10}" else "$intPart.${dec.toString().padStart(2, '0')}"
    }
}
