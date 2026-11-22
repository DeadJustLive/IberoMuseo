// @pca:start
// @id(feature.checkout.route)
// @kind(component)
// @limit(lines: 105)
// @contract(composable: CheckoutRoute(courierName, shippingCostClp, itemsSubtotalClp, onNavigateToOrders, onNavigateHome, modifier, viewModel)
// @relates(feature.checkout.viewmodel)
// @relates(feature.checkout.screen)
// @relates(data.local.session)
// @desc(Punto de entrada stateful para la pasarela de pagos T16-01)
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
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.checkout.viewmodel.CheckoutViewModel
import cl.duoc.iberomuseos.features.shipping.data.ShippingCalculatorService
import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination

@Composable
fun CheckoutRoute(
    courierName: String = "Starken Nacional",
    shippingCostClp: Int = 4070,
    itemsSubtotalClp: Int = 0,
    onNavigateToOrders: () -> Unit = {},
    onNavigateHome: () -> Unit = {},
    onNavigateToCart: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CheckoutViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val cartItems by CartSessionStore.itemsFlow.collectAsStateWithLifecycle()
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()

    LaunchedEffect(cartItems, uiState) {
        if (cartItems.isEmpty() && uiState is CheckoutUiState.Form) onNavigateToCart()
    }

    val liveSubtotal = remember(cartItems) { cartItems.sumOf { (it.unitPrice * it.quantity).toInt() } }
    val physicalWeightKg = remember(cartItems) {
        cartItems.filter { !it.isVirtual }.sumOf { it.weightKg * it.quantity.toDouble() }
    }
    val availableQuotes: List<CourierQuote> = remember(physicalWeightKg) {
        if (physicalWeightKg <= 0.0) emptyList()
        else ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, physicalWeightKg)
    }

    var selectedCourierId by rememberSaveable { mutableStateOf("starken") }
    val activeQuote = remember(availableQuotes, selectedCourierId) {
        availableQuotes.firstOrNull { it.id == selectedCourierId && it.status is CourierQuoteStatus.Available }
            ?: availableQuotes.firstOrNull { it.status is CourierQuoteStatus.Available }
    }

    LaunchedEffect(liveSubtotal, physicalWeightKg, activeQuote, courierName, shippingCostClp, session) {
        val quoteName = if (physicalWeightKg <= 0.0 && cartItems.isNotEmpty()) {
            "Modalidad Virtual Exenta (0 kg)"
        } else if (activeQuote != null) {
            activeQuote.name
        } else {
            courierName
        }
        val cost = if (physicalWeightKg <= 0.0 && cartItems.isNotEmpty()) {
            0
        } else if (activeQuote != null) {
            (activeQuote.status as? CourierQuoteStatus.Available)?.totalClp ?: shippingCostClp
        } else {
            shippingCostClp
        }
        viewModel.setShippingQuote(
            courierName = quoteName,
            shippingCostClp = cost,
            itemsSubtotalClp = liveSubtotal,
            discountPercentage = session.discountPercentage,
            discountBadge = session.badgeLabel,
        )
    }

    CheckoutScreen(
        uiState = uiState,
        onSelectMethod = viewModel::selectPaymentMethod,
        onToggleSimulateError = viewModel::toggleSimulateGatewayError,
        onConfirmPayment = { viewModel.confirmPayment(context, cartItems = cartItems) },
        onRetryPayment = { viewModel.retryPayment(context, cartItems = cartItems) },
        onBackToForm = viewModel::backToForm,
        onNavigateToOrders = onNavigateToOrders,
        onNavigateHome = onNavigateHome,
        modifier = modifier,
        physicalWeightKg = physicalWeightKg,
        courierQuotes = availableQuotes,
        selectedCourierId = activeQuote?.id ?: selectedCourierId,
        onSelectCourier = { selectedCourierId = it },
        onGatewaySuccess = { viewModel.onGatewayPaymentCompleted(context) },
        onGatewayError = viewModel::onGatewayPaymentFailed,
    )
}
