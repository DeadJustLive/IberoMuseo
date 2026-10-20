// @pca:start
// @id(feature.checkout.route)
// @kind(component)
// @limit(lines: 95)
// @contract(composable: CheckoutRoute(courierName, shippingCostClp, itemsSubtotalClp, onNavigateToOrders, onNavigateHome, modifier, viewModel)
// @relates(feature.checkout.viewmodel)
// @relates(feature.checkout.screen)
// @relates(data.local.sync)
// @relates(feature.shipping.service)
// @relates(feature.shipping.model)
// @desc(Punto de entrada stateful de Pasarela de Pago exclusiva del Carrito: calcula subtotal, peso y couriers desde CartSessionStore)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel
import cl.duoc.iberomuseos.features.shipping.data.ShippingCalculatorService
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination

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
    val cartItems by CartSessionStore.itemsFlow.collectAsStateWithLifecycle()

    val liveSubtotal = remember(cartItems, itemsSubtotalClp) {
        if (cartItems.isNotEmpty()) cartItems.sumOf { it.subtotal } else itemsSubtotalClp
    }
    val physicalWeightKg = remember(cartItems) {
        cartItems.filter { !it.isVirtual }.sumOf { it.weightKg * it.quantity }
    }
    val availableQuotes = remember(physicalWeightKg) {
        if (physicalWeightKg <= 0.0) emptyList()
        else ShippingCalculatorService.quoteCouriers(ShippingDestination.CHILE, physicalWeightKg)
    }

    var selectedCourierId by rememberSaveable { mutableStateOf("starken") }
    val activeQuote = remember(availableQuotes, selectedCourierId) {
        availableQuotes.firstOrNull { it.id == selectedCourierId && it.status is CourierQuoteStatus.Available }
            ?: availableQuotes.firstOrNull { it.status is CourierQuoteStatus.Available }
    }

    LaunchedEffect(liveSubtotal, physicalWeightKg, activeQuote, courierName, shippingCostClp) {
        if (physicalWeightKg <= 0.0 && cartItems.isNotEmpty()) {
            viewModel.setShippingQuote(
                courierName = "Modalidad Virtual Exenta (0 kg)",
                shippingCostClp = 0,
                itemsSubtotalClp = liveSubtotal,
            )
        } else if (activeQuote != null) {
            val cost = (activeQuote.status as? CourierQuoteStatus.Available)?.totalClp ?: shippingCostClp
            viewModel.setShippingQuote(
                courierName = activeQuote.name,
                shippingCostClp = cost,
                itemsSubtotalClp = liveSubtotal,
            )
        } else {
            viewModel.setShippingQuote(
                courierName = courierName,
                shippingCostClp = shippingCostClp,
                itemsSubtotalClp = liveSubtotal,
            )
        }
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
        physicalWeightKg = physicalWeightKg,
        courierQuotes = availableQuotes,
        selectedCourierId = activeQuote?.id ?: selectedCourierId,
        onSelectCourier = { selectedCourierId = it },
    )
}
