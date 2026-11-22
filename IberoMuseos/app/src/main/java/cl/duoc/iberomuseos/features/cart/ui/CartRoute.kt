// @pca:start
// @id(feature.cart.route)
// @kind(component)
// @limit(lines: 95)
// @contract(composable: CartRoute(onContinueToShipping, onExploreCatalog, modifier, viewModel)
// @relates(feature.cart.viewmodel)
// @relates(feature.cart.state)
// @relates(feature.cart.screen)
// @desc(Composable stateful del Carrito: observa el ViewModel, gestiona el snackbar de deshacer, el diálogo de vaciado y la navegación)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.cart.model.toTotals
import cl.duoc.iberomuseos.features.cart.viewmodel.CartViewModel
import cl.duoc.iberomuseos.features.shipping.data.ShippingCalculatorService
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination

@Composable
fun CartRoute(
    onContinueToShipping: (courierName: String, shippingCost: Int) -> Unit = { _, _ -> },
    onExploreCatalog: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = viewModel(factory = CartViewModel.factory()),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    var selectedCourierId by rememberSaveable { mutableStateOf("starken") }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            if (event is CartEvent.ItemRemoved) {
                val res = snackbarHostState.showSnackbar(context.getString(R.string.cart_snackbar_removed, event.title), context.getString(R.string.cart_snackbar_undo), duration = SnackbarDuration.Short)
                if (res == SnackbarResult.ActionPerformed) viewModel.onUndoRemove()
            }
        }
    }

    val quotes = remember(uiState) {
        val weight = (uiState as? CartUiState.Success)?.totals?.physicalWeightKg ?: 0.0
        if (weight > 0.0) ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, weight) else emptyList()
    }
    val selectedQuote = quotes.firstOrNull { it.id == selectedCourierId } ?: quotes.firstOrNull()
    val courierName = selectedQuote?.name ?: "Starken Nacional"
    val shippingCost = (selectedQuote?.status as? CourierQuoteStatus.Available)?.totalClp ?: 0

    val effectiveUiState = remember(uiState, shippingCost, courierName, session) {
        val success = uiState as? CartUiState.Success
        if (success != null) {
            val isPhys = success.totals.physicalWeightKg > 0.0
            val updated = success.items.toTotals(
                shippingCost = if (isPhys) shippingCost else 0,
                courierName = if (isPhys) courierName else "",
                discountPercentage = session.discountPercentage,
                roleBadge = session.badgeLabel,
            )
            success.copy(totals = updated)
        } else uiState
    }

    CartScreen(
        uiState = effectiveUiState,
        actions = CartActions(
            onIncrement = viewModel::onIncrement, onDecrement = viewModel::onDecrement, onRemove = viewModel::onRemove,
            onClearRequest = { showClearDialog = true }, onClearConfirm = { showClearDialog = false; viewModel.onClear() },
            onClearDismiss = { showClearDialog = false },
            onContinue = {
                viewModel.onContinue {
                    val isPhys = (effectiveUiState as? CartUiState.Success)?.totals?.let { it.physicalWeightKg > 0.0 } ?: false
                    onContinueToShipping(if (isPhys) courierName else "Digital", if (isPhys) shippingCost else 0)
                }
            },
            onExploreCatalog = onExploreCatalog, onRetry = viewModel::onRetry,
        ),
        snackbarHostState = snackbarHostState, showClearDialog = showClearDialog,
        modifier = modifier, courierQuotes = quotes, selectedCourierId = selectedCourierId,
        onSelectCourier = { selectedCourierId = it },
    )
}
