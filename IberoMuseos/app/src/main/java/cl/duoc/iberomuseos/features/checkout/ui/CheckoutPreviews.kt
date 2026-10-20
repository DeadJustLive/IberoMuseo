// @pca:start
// @id(feature.checkout.previews)
// @kind(component)
// @limit(lines: 90)
// @contract(previews: CheckoutFormPreview, CheckoutConfirmedPreview, CheckoutErrorPreview)
// @relates(feature.checkout.screen)
// @relates(core.theme)
// @desc(Previews de pasarela de pago en estados Form, Confirmed y PaymentError)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod

@Preview(showBackground = true)
@Composable
private fun CheckoutFormPreview() {
    IberoMuseosTheme {
        CheckoutScreen(
            uiState = CheckoutUiState.Form(),
            onSelectMethod = {},
            onToggleSimulateError = {},
            onConfirmPayment = {},
            onRetryPayment = {},
            onBackToForm = {},
            onNavigateToOrders = {},
            onNavigateHome = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckoutConfirmedPreview() {
    IberoMuseosTheme {
        CheckoutScreen(
            uiState = CheckoutUiState.Confirmed(
                orderCode = "#2026-06",
                totalClp = 27060,
                courierName = "Starken Nacional",
                paymentMethod = PaymentMethod.WEBPAY,
                transactionUuid = "a8f5f167-9c44-4b20-88e2-991a03c1b704",
            ),
            onSelectMethod = {},
            onToggleSimulateError = {},
            onConfirmPayment = {},
            onRetryPayment = {},
            onBackToForm = {},
            onNavigateToOrders = {},
            onNavigateHome = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CheckoutErrorPreview() {
    IberoMuseosTheme {
        CheckoutScreen(
            uiState = CheckoutUiState.PaymentError(
                errorCode = "GATEWAY_TIMEOUT (504)",
                message = "Tu solicitud no ha sido cobrada ni perdida.",
                transactionUuid = "a8f5f167-9c44-4b20-88e2-991a03c1b704",
            ),
            onSelectMethod = {},
            onToggleSimulateError = {},
            onConfirmPayment = {},
            onRetryPayment = {},
            onBackToForm = {},
            onNavigateToOrders = {},
            onNavigateHome = {},
        )
    }
}
