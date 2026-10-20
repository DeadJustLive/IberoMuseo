// @pca:start
// @id(feature.checkout.viewmodel)
// @kind(viewmodel)
// @limit(lines: 135)
// @contract(viewmodel: CheckoutViewModel(uiState, setShippingQuote, selectPaymentMethod, toggleSimulateGatewayError, confirmPayment, retryPayment, backToForm)
// @relates(feature.checkout.state)
// @relates(feature.checkout.model)
// @relates(feature.orders.sampledata)
// @relates(feature.orders.model)
// @desc(ViewModel de pasarela de pago con idempotencia EC-04 y creacion de orden en Mis Solicitudes)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Gestiona el flujo de pago, llave de idempotencia UUID v4 (EC-04) y alta en Mis Solicitudes.
 */
class CheckoutViewModel : ViewModel() {

    private var lastFormState = CheckoutUiState.Form(
        transactionUuid = UUID.randomUUID().toString(),
    )

    private val _uiState = MutableStateFlow<CheckoutUiState>(lastFormState)
    val uiState: StateFlow<CheckoutUiState> = _uiState.asStateFlow()

    fun setShippingQuote(courierName: String, shippingCostClp: Int, itemsSubtotalClp: Int = 22990) {
        val current = _uiState.value
        if (current is CheckoutUiState.Form) {
            val updated = current.copy(
                itemsSubtotalClp = itemsSubtotalClp,
                courierName = courierName,
                shippingCostClp = shippingCostClp,
                totalClp = itemsSubtotalClp + shippingCostClp,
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

    fun confirmPayment(processingDelayMs: Long = 1000L) {
        if (_uiState.value is CheckoutUiState.Processing) return
        val form = lastFormState
        _uiState.value = CheckoutUiState.Processing(transactionUuid = form.transactionUuid)

        viewModelScope.launch {
            if (processingDelayMs > 0L) delay(processingDelayMs)
            if (form.simulateGatewayError) {
                _uiState.value = CheckoutUiState.PaymentError(
                    errorCode = "GATEWAY_TIMEOUT (504)",
                    message = "Tu solicitud no ha sido cobrada ni perdida. Puedes reintentar de forma segura con el mismo identificador de transacción.",
                    transactionUuid = form.transactionUuid,
                )
            } else {
                val orderCode = "#2026-06"
                OrdersSampleData.addOrder(
                    OrderSummary(
                        id = "order-${form.transactionUuid.take(8)}",
                        code = orderCode,
                        dateLabel = "Hoy · Recién creada",
                        status = OrderStatus.PENDING,
                        courierLabel = form.courierName,
                        subtotalClp = form.itemsSubtotalClp,
                        shippingClp = form.shippingCostClp,
                        totalClp = form.totalClp,
                        items = listOf(
                            OrderLineItem(
                                title = "Solicitud Museológica Confirmada",
                                modalityLabel = "Patrimonio & Catálogo",
                                priceClp = form.itemsSubtotalClp,
                            ),
                        ),
                    ),
                )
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

    fun retryPayment(processingDelayMs: Long = 900L) {
        lastFormState = lastFormState.copy(simulateGatewayError = false)
        confirmPayment(processingDelayMs = processingDelayMs)
    }

    fun backToForm() {
        _uiState.value = lastFormState
    }
}
