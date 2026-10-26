// @pca:start
// @id(feature.cart.screen)
// @kind(component)
// @limit(lines: 200)
// @contract(composable: CartScreen(uiState, actions, snackbarHostState, showClearDialog, modifier)
// @relates(feature.cart.state)
// @relates(feature.cart.model)
// @relates(feature.cart.itemcard)
// @relates(feature.cart.shipping.section)
// @relates(feature.cart.summarycard)
// @relates(feature.cart.cleardialog)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(core.theme)
// @desc(Pantalla stateless del Carrito con textos centralizados multi-idioma, encabezados semánticos TalkBack y diálogo de vaciado)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.accessibility.a11yLiveAnnouncement
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.cart.ui.components.CartCapa8Banner
import cl.duoc.iberomuseos.features.cart.ui.components.CartItemCard
import cl.duoc.iberomuseos.features.cart.ui.components.CartShippingSection
import cl.duoc.iberomuseos.features.cart.ui.components.CartSummaryCard
import cl.duoc.iberomuseos.features.cart.ui.components.ClearCartDialog
import cl.duoc.iberomuseos.features.shipping.model.CourierQuote

private val STATE_ICON_SIZE = 56.dp
private val STATE_TEXT_MAX_WIDTH = 280.dp

data class CartActions(
    val onIncrement: (String) -> Unit,
    val onDecrement: (String) -> Unit,
    val onRemove: (String) -> Unit,
    val onClearRequest: () -> Unit,
    val onClearConfirm: () -> Unit,
    val onClearDismiss: () -> Unit,
    val onContinue: () -> Unit,
    val onExploreCatalog: () -> Unit,
    val onRetry: () -> Unit,
)

@Composable
fun CartScreen(
    uiState: CartUiState,
    actions: CartActions,
    snackbarHostState: SnackbarHostState,
    showClearDialog: Boolean,
    modifier: Modifier = Modifier,
    courierQuotes: List<CourierQuote> = emptyList(),
    selectedCourierId: String? = null,
    onSelectCourier: (String) -> Unit = {},
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            CartUiState.Loading -> CartLoadingState()
            CartUiState.Empty -> CartEmptyState(onExploreCatalog = actions.onExploreCatalog)
            is CartUiState.Error -> CartErrorState(message = uiState.message, onRetry = actions.onRetry)
            is CartUiState.Success -> CartSuccessContent(
                state = uiState, actions = actions, courierQuotes = courierQuotes,
                selectedCourierId = selectedCourierId, onSelectCourier = onSelectCourier,
            )
        }
        SnackbarHost(hostState = snackbarHostState, modifier = Modifier.align(Alignment.BottomCenter).padding(spacing.md))
    }
    if (showClearDialog) ClearCartDialog(onConfirm = actions.onClearConfirm, onDismiss = actions.onClearDismiss)
}

@Composable
private fun CartSuccessContent(
    state: CartUiState.Success,
    actions: CartActions,
    courierQuotes: List<CourierQuote>,
    selectedCourierId: String?,
    onSelectCourier: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings.cart
    val physicalItems = remember(state.items) { state.items.filter { !it.isVirtual } }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item(key = "header") {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = s.listHeader, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.a11yHeader())
                TextButton(onClick = actions.onClearRequest, enabled = !state.isProcessing) { Text(text = s.clearAction) }
            }
        }
        items(items = state.items, key = { it.id }) { item ->
            CartItemCard(
                item = item, isProcessing = state.isProcessing,
                onIncrement = { actions.onIncrement(item.id) },
                onDecrement = { actions.onDecrement(item.id) },
                onRemove = { actions.onRemove(item.id) },
            )
        }
        item(key = "capa8") { CartCapa8Banner() }
        item(key = "shipping") {
            CartShippingSection(
                physicalItems = physicalItems,
                physicalWeightKg = state.totals.physicalWeightKg,
                courierQuotes = courierQuotes,
                selectedCourierId = selectedCourierId,
                onSelectCourier = onSelectCourier,
            )
        }
        item(key = "summary") {
            CartSummaryCard(totals = state.totals, isProcessing = state.isProcessing, onContinue = actions.onContinue, onExploreCatalog = actions.onExploreCatalog)
        }
    }
}

@Composable
private fun CartLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg).a11yLiveAnnouncement(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(text = stringResource(R.string.cart_loading), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CartEmptyState(onExploreCatalog: () -> Unit, modifier: Modifier = Modifier) {
    val s = appStrings.cart
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
    ) {
        Icon(imageVector = Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(STATE_ICON_SIZE))
        Text(text = s.emptyTitle, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.a11yHeader())
        Text(text = s.emptyMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = STATE_TEXT_MAX_WIDTH))
        Button(onClick = onExploreCatalog) { Text(text = s.emptyCta) }
    }
}

@Composable
private fun CartErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg).a11yLiveAnnouncement(assertive = true),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
    ) {
        Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(STATE_ICON_SIZE))
        Text(text = stringResource(R.string.cart_error_title), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center, modifier = Modifier.a11yHeader())
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = STATE_TEXT_MAX_WIDTH))
        OutlinedButton(onClick = onRetry) { Text(text = appStrings.home.retryButton) }
    }
}
