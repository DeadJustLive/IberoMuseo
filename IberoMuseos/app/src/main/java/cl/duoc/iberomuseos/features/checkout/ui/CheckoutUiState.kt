// @pca:start
// @id(feature.checkout.state)
// @kind(state)
// @limit(lines: 75)
// @contract(state: CheckoutUiState(Form, Processing, Confirmed, PaymentError)
// @relates(feature.checkout.model)
// @desc(Estados sellados de UI para la pasarela de pagos: Form, Processing, Confirmed, PaymentError)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui

import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod

/**
 * Contrato de estado sellado para la Pasarela de Pagos (US-10 / T16-01).
 */
sealed interface CheckoutUiState {
    /** Paso de selección de método de pago y resumen financiero con llave de idempotencia. */
    data class Form(
        val selectedMethod: PaymentMethod = PaymentMethod.WEBPAY,
        val itemsSubtotalClp: Int = 22990,
        val courierName: String = "Starken Nacional",
        val shippingCostClp: Int = 4070,
        val totalClp: Int = 27060,
        val transactionUuid: String = "a8f5f167-9c44-4b20-88e2-991a03c1b704",
        val simulateGatewayError: Boolean = false,
        val discountClp: Int = 0,
        val discountBadge: String = "",
    ) : CheckoutUiState

    /** Estado de procesamiento con bloqueo del botón de pago para evitar doble cobro (EC-04). */
    data class Processing(
        val transactionUuid: String,
        val message: String = "Procesando pago con la pasarela... Por favor no cierres ni retrocedas",
    ) : CheckoutUiState

    /** Paso de pago interactivo embebido en WebView (Flow.cl Sandbox o simulador). */
    data class GatewayWebView(
        val checkoutUrl: String,
        val paymentToken: String,
        val orderCode: String,
        val totalClp: Int,
        val courierName: String,
        val paymentMethod: PaymentMethod,
        val transactionUuid: String,
    ) : CheckoutUiState

    /** Estado de éxito post-pago con orden generada. */
    data class Confirmed(
        val orderCode: String,
        val totalClp: Int,
        val courierName: String,
        val paymentMethod: PaymentMethod,
        val transactionUuid: String,
    ) : CheckoutUiState

    /** Estado de error de pasarela (ej. HTTP 504) preservando la solicitud y el UUID de idempotencia. */
    data class PaymentError(
        val errorCode: String,
        val message: String,
        val transactionUuid: String,
    ) : CheckoutUiState
}
