// @pca:start
// @id(feature.checkout.route)
// @kind(component)
// @limit(lines: 85)
// @contract(composable: CheckoutRoute(courierName, shippingCostClp, itemsSubtotalClp, onNavigateToOrders, onNavigateHome, modifier, viewModel)
// @relates(feature.checkout.viewmodel)
// @relates(feature.checkout.screen)
// @desc(Punto de entrada stateful para la pasarela de pagos T16-01)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel

/**
 * Conecta [CheckoutViewModel] con [CheckoutScreen] para su integración en navegación.
 */
@Composable
fun CheckoutRoute(
    courierName: String = "Starken Nacional",
    shippingCostClp: Int = 4070,
    itemsSubtotalClp: Int = 22990,
    onNavigateToOrders: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(courierName, shippingCostClp, itemsSubtotalClp) {
        viewModel.setShippingQuote(
            courierName = courierName,
            shippingCostClp = shippingCostClp,
            itemsSubtotalClp = itemsSubtotalClp,
        )
    }

    CheckoutScreen(
        uiState = uiState,
        onSelectMethod = viewModel::selectPaymentMethod,
        onToggleSimulateError = viewModel::toggleSimulateGatewayError,
        onConfirmPayment = { viewModel.confirmPayment() },
        onRetryPayment = { viewModel.retryPayment() },
        onBackToForm = viewModel::backToForm,
        onNavigateToOrders = onNavigateToOrders,
        onNavigateHome = onNavigateHome,
        modifier = modifier,
    )
}
